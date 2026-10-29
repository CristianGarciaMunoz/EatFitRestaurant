# 6.12. Diseño Inicial de Clases

En este apartado se especifica la estructura inicial orientada a objetos para la aplicación **EatFit Restaurant**. Se definen las clases Java principales organizadas en paquetes siguiendo el patrón arquitectónico **Modelo-Vista-Controlador (MVC)**, detallando sus atributos, responsabilidades, métodos fundamentales y las relaciones de agregación y composición que rigen el dominio del sistema.

---

## 6.12.1. Estructura de paquetes del proyecto

El código fuente de la aplicación se estructurará bajo el dominio base `com.eatfit`, manteniendo una clara separación de responsabilidades:

* **`com.eatfit.model`**: Contiene las clases de entidad, DTOs y POJOs que representan las estructuras de datos y conceptos clave del negocio.
* **`com.eatfit.service`**: Encapsula los servicios con la lógica de negocio, reglas de validación (ej. restricción **RN-01** de $k \le 8$ ingredientes por bol) y los motores de cálculo nutricional dinámico.
* **`com.eatfit.dao`**: Agrupa las interfaces y clases de acceso a datos (*Data Access Objects*) encargadas de ejecutar la persistencia en la base de datos relacional MySQL.
* **`com.eatfit.controller`**: Aloja los controladores que reciben e interpretan los eventos de usuario desde la interfaz gráfica (tablet kiosco) y coordinan las operaciones con los servicios.

---

## 6.12.2. Descripción detallada de las clases principales

### A. Capa del Modelo (`com.eatfit.model`)

#### 1. `Ingrediente`
* **Descripción:** Modela un alimento individual del catálogo con sus valores de referencia nutricional por cada $100\text{g}$, precio, estado de disponibilidad y alérgenos asociados.
* **Atributos:**
    * `- idIngrediente: int`
    * `- nombre: String`
    * `- categoria: String`
    * `- calorias100g: double`
    * `- proteinas100g: double`
    * `- carbohidratos100g: double`
    * `- grasas100g: double`
    * `- precio100g: double`
    * `- stockDisponibleG: int`
    * `- activo: boolean`
    * `- alergenos: List<Alergeno>`
* **Métodos principales:**
    * `+ tieneStockSuficiente(int gramos): boolean`
    * `+ descontarStock(int gramos): void`
    * Getters y Setters correspondientes.

#### 2. `LineaBol`
* **Descripción:** Clase de asociación que vincula un `Ingrediente` específico con la cantidad exacta en gramos ($g$) seleccionada por el cliente dentro de un bol personalizado. Resuelve el desacoplamiento relacional en Java y calcula el aporte proporcional individual.
* **Atributos:**
    * `- ingrediente: Ingrediente`
    * `- cantidadGramos: int`
* **Métodos principales:**
    * `+ calcularCalorias(): double` $\rightarrow \left( \frac{\text{cantidadGramos}}{100} \times \text{calorias100g} \right)$
    * `+ calcularProteinas(): double` $\rightarrow \left( \frac{\text{cantidadGramos}}{100} \times \text{proteinas100g} \right)$
    * `+ calcularCarbohidratos(): double` $\rightarrow \left( \frac{\text{cantidadGramos}}{100} \times \text{carbohidratos100g} \right)$
    * `+ calcularGrasas(): double` $\rightarrow \left( \frac{\text{cantidadGramos}}{100} \times \text{grasas100g} \right)$
    * `+ calcularPrecio(): double` $\rightarrow \left( \frac{\text{cantidadGramos}}{100} \times \text{precio100g} \right)$

#### 3. `BolPersonalizado`
* **Descripción:** Representa una receta a medida configurada por el cliente. Contiene la lista de elementos `LineaBol` y acumula las métricas nutricionales totales.
* **Atributos:**
    * `- idBol: int`
    * `- fechaCreacion: LocalDateTime`
    * `- lineas: List<LineaBol>`
* **Métodos principales:**
    * `+ agregarIngrediente(Ingrediente ing, int gramos): boolean` (Valida **RN-01**: $k \le 8$ e invoca rango $1\text{g}-500\text{g}$).
    * `+ eliminarIngrediente(Ingrediente ing): boolean`
    * `+ calcularCaloriasTotales(): double`
    * `+ calcularProteinasTotales(): double`
    * `+ calcularCarbohidratosTotales(): double`
    * `+ calcularGrasasTotales(): double`
    * `+ calcularPrecioTotal(): double`

#### 4. `PlatoFijo`
* **Descripción:** Modela los platos o combinaciones cerradas del menú predefinido del restaurante (ej. boles especiales de la casa, ensaladas).
* **Atributos:**
    * `- idPlatoFijo: int`
    * `- nombre: String`
    * `- descripcion: String`
    * `- precioBase: double`
    * `- disponible: boolean`
    * `- ingredientesBase: List<Ingrediente>`

#### 5. `Comanda`
* **Descripción:** Agrupa la solicitud global emitida desde la tablet de una mesa, conteniendo tanto boles personalizados como platos fijos.
* **Atributos:**
    * `- idComanda: int`
    * `- numeroMesa: int`
    * `- fechaHora: LocalDateTime`
    * `- estado: String`
    * `- boles: List<BolPersonalizado>`
    * `- platosFijos: List<PlatoFijo>`
* **Métodos principales:**
    * `+ agregarBol(BolPersonalizado bol): void`
    * `+ agregarPlatoFijo(PlatoFijo plato): void`
    * `+ calcularPrecioTotalComanda(): double`

#### 6. `Alergeno`
* **Descripción:** Modela las sustancias catalogadas que causan alergias o intolerancias alimentarias.
* **Atributos:**
    * `- idAlergeno: int`
    * `- nombre: String`
    * `- descripcion: String`

#### 7. `Administrador`
* **Descripción:** Registra el perfil de seguridad del personal autorizado para el módulo de administración.
* **Atributos:**
    * `- idAdmin: int`
    * `- usuario: String`
    * `- passwordHash: String`
    * `- nombreCompleto: String`

---

### B. Capa de Servicios (`com.eatfit.service`)

#### 1. `CalculadoraNutricionalService`
* **Responsabilidad:** Motor numérico desacoplado encargado del recálculo dinámico en tiempo real ($\le 200\text{ms}$).
* **Métodos principales:**
    * `+ calcularNutrienteProporcional(double valor100g, int gramos): double`
    * `+ obtenerResumenNutricional(BolPersonalizado bol): Map<String, Double>`

#### 2. `ComandaService`
* **Responsabilidad:** Coordina la validación de las reglas de negocio (**RN-01** límite 8 ingredientes, **RN-03** verificación de stock) y gestiona el flujo de envío a cocina con la capa DAO.
* **Métodos principales:**
    * `+ validarLimiteIngredientes(BolPersonalizado bol): boolean`
    * `+ validarStockDisponible(BolPersonalizado bol): boolean`
    * `+ procesarYEnviarComanda(Comanda comanda): boolean`

#### 3. `AsistenteIAService`
* **Responsabilidad:** Construye el contexto formateado a partir del catálogo de alimentos en BD y realiza peticiones asíncronas a la API de IA (OpenAI / Gemini) para responder consultas nutricionales (**RNF-09**).
* **Métodos principales:**
    * `+ consultarAsistente(String preguntaCliente): String`

---

### C. Capa de Acceso a Datos (`com.eatfit.dao`)

#### 1. `IngredienteDAO` (Interfaz)
* **Métodos principales:**
    * `+ findById(int id): Ingrediente`
    * `+ findAllActivos(): List<Ingrediente>`
    * `+ updateStock(int idIngrediente, int gramosConsumidos): boolean`

#### 2. `ComandaDAO` (Interfaz)
* **Métodos principales:**
    * `+ save(Comanda comanda): boolean`
    * `+ findById(int id): Comanda`

---

## 6.12.3. Diagrama UML de Clases

![img.png](../img/diagramaUML.png)