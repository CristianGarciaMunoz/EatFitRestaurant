package com.eatfit.service;

import com.eatfit.dao.IngredienteDAO;
import com.eatfit.dao.IngredienteDAOImpl;
import com.eatfit.dao.PlatoFijoDAO;
import com.eatfit.dao.PlatoFijoDAOImpl;
import com.eatfit.model.Ingrediente;
import com.eatfit.model.PlatoFijo;
import com.eatfit.util.ConfigLoader;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Servicio encargado de la integración con la API REST de Google Gemini (gemini-2.5-flash).
 * Inyecta el contexto de catálogo real del restaurante (RN-08) y provee modo degradado ante fallos (RNF-09, CL-11).
 */
public class AsistenteIAService {

    /** Registro de mensajes (java.util.logging) de esta clase. */
    private static final Logger LOGGER = Logger.getLogger(AsistenteIAService.class.getName());

    /**
     * Respuesta que se muestra cuando Gemini no está disponible (sin clave, sin red o error): modo degradado (RNF-09).
     */
    public static final String MENSAJE_MODO_DEGRADADO =
            "El Asistente Nutricional no está disponible en este momento. " +
            "Puedes consultar nuestra carta fija o crear tu bol personalizado con recálculo dinámico.";

    /** Tiempo máximo de espera de la conexión y de la respuesta de Gemini. */
    private static final Duration TIMEOUT = Duration.ofSeconds(15);

    private final IngredienteDAO ingredienteDAO;
    private final PlatoFijoDAO platoFijoDAO;
    private final HttpClient httpClient;
    private final Gson gson;

    /** Crea el servicio con los DAO reales y un {@link HttpClient} con tiempo de espera. */
    public AsistenteIAService() {
        this(new IngredienteDAOImpl(), new PlatoFijoDAOImpl(), crearHttpClientSeguro());
    }

    /**
     * Crea el servicio recibiendo sus dependencias (inyección de dependencias, útil en pruebas).
     *
     * @param ingredienteDAO DAO de ingredientes para construir el contexto
     * @param platoFijoDAO   DAO de platos fijos para construir el contexto
     * @param httpClient     cliente HTTP; si es {@code null} se usa siempre el modo degradado
     */
    public AsistenteIAService(IngredienteDAO ingredienteDAO, PlatoFijoDAO platoFijoDAO, HttpClient httpClient) {
        this.ingredienteDAO = (ingredienteDAO != null) ? ingredienteDAO : new IngredienteDAOImpl();
        this.platoFijoDAO = (platoFijoDAO != null) ? platoFijoDAO : new PlatoFijoDAOImpl();
        this.httpClient = (httpClient != null) ? httpClient : crearHttpClientSeguro();
        this.gson = new Gson();
    }

    /**
     * Crea el cliente HTTP con tiempo de espera. Si no se puede crear, devuelve {@code null}
     * y el asistente funcionará en modo degradado en lugar de bloquear la app.
     *
     * @return cliente HTTP, o {@code null} si no se pudo crear
     */
    private static HttpClient crearHttpClientSeguro() {
        try {
            return HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
        } catch (Throwable t) {
            LOGGER.log(Level.WARNING, "No se pudo inicializar HttpClient (modo degradado activo para Asistente IA): {0}", t.getMessage());
            return null;
        }
    }

    /**
     * Procesa una consulta nutricional del cliente consultando a la API de Google Gemini.
     * Incorpora los alimentos reales con stock de la base de datos (RN-08) y activa el modo degradado si falla (RNF-09).
     *
     * @param preguntaCliente Texto formulado por el cliente en la tablet
     * @return Respuesta del asistente o mensaje amistoso de modo degradado
     */
    public String consultarAsistente(String preguntaCliente) {
        if (preguntaCliente == null || preguntaCliente.trim().isEmpty()) {
            return "Por favor, escribe una pregunta sobre nutrición o sobre los platos e ingredientes de nuestra carta.";
        }

        String apiKey = ConfigLoader.getGeminiApiKey();
        String model = ConfigLoader.getGeminiModel();

        // 1. Validar cliente HTTP y clave de API presente
        if (httpClient == null) {
            LOGGER.log(Level.WARNING, "HttpClient no disponible. Activando modo degradado.");
            return MENSAJE_MODO_DEGRADADO;
        }

        if (apiKey == null || apiKey.trim().isEmpty() || apiKey.contains("TU_API_KEY")) {
            LOGGER.log(Level.WARNING, "Clave de API de Gemini no configurada o plantilla sin editar. Activando modo degradado.");
            return MENSAJE_MODO_DEGRADADO;
        }

        try {
            // 2. Construir el contexto en base al catálogo real con stock (RN-08)
            String promptContextualizado = construirPromptConContexto(preguntaCliente.trim());

            // 3. Preparar el JSON para la API REST de Gemini v1beta
            String jsonPayload = construirPayloadJson(promptContextualizado);

            // Seguridad (AUD-01): la clave NO va en la URL (?key=...), porque las URL quedan
            // registradas en logs, proxies y trazas de excepción. Se envía en la cabecera
            // x-goog-api-key, que es el método que admite la API de Gemini.
            String url = String.format("https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent",
                    model);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(TIMEOUT)
                    .header("Content-Type", "application/json")
                    .header("x-goog-api-key", apiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(jsonPayload, StandardCharsets.UTF_8))
                    .build();

            // 4. Ejecución de la llamada HTTP
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

            if (response.statusCode() == 200) {
                return parsearRespuestaGemini(response.body());
            } else {
                // Solo se registra el código HTTP: el cuerpo de error puede repetir datos de la petición
                LOGGER.log(Level.WARNING, "Llamada a Gemini API fallida con código HTTP {0}",
                        response.statusCode());
                return MENSAJE_MODO_DEGRADADO;
            }

        } catch (Exception e) {
            // RNF-09 / CL-11: Manejo de errores de red, timeout o caídas de la API sin crash
            LOGGER.log(Level.SEVERE, "Excepción durante la comunicación con la API de Gemini: " + e.getMessage(), e);
            return MENSAJE_MODO_DEGRADADO;
        }
    }

    /**
     * Construye el prompt inyectando el menú y catálogo real de la base de datos (RN-08).
     */
    private String construirPromptConContexto(String preguntaCliente) {
        StringBuilder sb = new StringBuilder();
        sb.append("Eres el Asistente Nutricional oficial de 'EatFit Restaurant'. ")
          .append("Tu misión es asesorar a los clientes en la tablet de mesa de manera amable, profesional y orientada al fitness/wellness.\n\n")
          .append("REGLA ESTRICTA: Recomienda ÚNICAMENTE los platos fijos e ingredientes disponibles en nuestra carta real. ")
          .append("No inventes alimentos, marcas ni ingredientes que no figuren en la siguiente lista oficial:\n\n");

        sb.append("--- PLATOS FIJOS DISPONIBLES EN CARTA ---\n");
        // Solo platos que se pueden pedir ahora: activos en carta y con stock de todos sus ingredientes
        List<PlatoFijo> platos = platoFijoDAO.findAllDisponibles();
        platos.removeIf(p -> !p.isDisponibleParaPedir());
        if (platos.isEmpty()) {
            sb.append("(No hay platos fijos disponibles en este momento)\n");
        } else {
            for (PlatoFijo p : platos) {
                sb.append(String.format("- %s (%.2f€): %s [Calorías: %.0f kcal, Prot: %.1fg, Carb: %.1fg, Gras: %.1fg]\n",
                        p.getNombre(), p.getPrecioBase(), p.getDescripcion(),
                        p.getCaloriasTotales(), p.getProteinasTotales(), p.getCarbohidratosTotales(), p.getGrasasTotales()));
            }
        }

        sb.append("\n--- INGREDIENTES ACTIVOS CON STOCK DISPONIBLE ---\n");
        List<Ingrediente> ingredientes = ingredienteDAO.findAllActivos();
        for (Ingrediente ing : ingredientes) {
            if (ing.getStockDisponibleG() > 0) {
                sb.append(String.format("- [%s] %s (%.2f€/100g) -> %.0f kcal/100g, Prot: %.1fg, Carb: %.1fg, Gras: %.1fg\n",
                        ing.getCategoria(), ing.getNombre(), ing.getPrecio100g(),
                        ing.getCalorias100g(), ing.getProteinas100g(), ing.getCarbohidratos100g(), ing.getGrasas100g()));
            }
        }

        sb.append("\nPREGUNTA DEL CLIENTE: ").append(preguntaCliente).append("\n\n")
          .append("Instrucciones de formato: Sé conciso y claro. Si sugieres un bol personalizado, especifica los ingredientes recomendados ")
          .append("y un gramaje estimado (máximo 8 ingredientes y entre 1g y 500g por ingrediente).");

        return sb.toString();
    }

    /**
     * Genera la estructura JSON requerida por la API de Gemini generateContent.
     */
    private String construirPayloadJson(String textoPrompt) {
        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", textoPrompt);

        JsonArray partsArray = new JsonArray();
        partsArray.add(textPart);

        JsonObject contentObj = new JsonObject();
        contentObj.add("parts", partsArray);

        JsonArray contentsArray = new JsonArray();
        contentsArray.add(contentObj);

        JsonObject root = new JsonObject();
        root.add("contents", contentsArray);

        return gson.toJson(root);
    }

    /**
     * Extrae el texto plano desde la respuesta JSON de Gemini.
     */
    private String parsearRespuestaGemini(String jsonResponse) {
        try {
            JsonObject root = JsonParser.parseString(jsonResponse).getAsJsonObject();
            JsonArray candidates = root.getAsJsonArray("candidates");
            if (candidates != null && candidates.size() > 0) {
                JsonObject candidate = candidates.get(0).getAsJsonObject();
                JsonObject content = candidate.getAsJsonObject("content");
                if (content != null) {
                    JsonArray parts = content.getAsJsonArray("parts");
                    if (parts != null && parts.size() > 0) {
                        JsonObject firstPart = parts.get(0).getAsJsonObject();
                        if (firstPart.has("text")) {
                            return firstPart.get("text").getAsString().trim();
                        }
                    }
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error al parsear el JSON de respuesta de Gemini: " + e.getMessage(), e);
        }
        return MENSAJE_MODO_DEGRADADO;
    }
}
