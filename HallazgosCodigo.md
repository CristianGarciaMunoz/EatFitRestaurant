\# Registro de Hallazgos, Ajustes y Mejoras Técnicas (EatFit Restaurant)



Este documento recopila los puntos detectados durante la revisión de código de las capas `model` y `dao` para su corrección funcional y su posterior aprovechamiento en los anexos de \*\*Refactorización\*\* y \*\*Optimización\*\* de \*Proyecto Integral II\*.



\---



\## 1. Correcciones Funcionales Pendientes (Bugs / Consistencia de Datos)



\- \[ ] \*\*Recuperación del importe real en el historial de comandas (`Comanda.java` y `ComandaDAOImpl.java`)\*\*

&#x20; - \*\*Ubicación:\*\* `src/main/java/com/eatfit/dao/ComandaDAOImpl.java` (métodos `findAll()` y `findById()`).

&#x20; - \*\*Problema detectado:\*\* Las consultas SQL seleccionan la columna `precio\_total` de la tabla `comandas`, pero al instanciar el objeto `Comanda` no se almacena ese valor ni se cargan sus boles/platos asociados. Al llamar posteriormente a `calcularPrecioTotalComanda()` desde el panel de administración (`P08`), devolverá `0.00 €`.

&#x20; - \*\*Solución prevista:\*\* Añadir un atributo `precioTotalPersistido` en `Comanda.java` (con su getter/setter) y poblarlo en `ComandaDAOImpl` con `rs.getDouble("precio\_total")`, haciendo que `calcularPrecioTotalComanda()` devuelva el sumatorio dinámico si hay ítems en memoria o el valor persistido si se cargó desde el historial.



\---



\## 2. Candidatos para el Anexo III — Refactorización (Apartado 3.5)



\- \[ ] \*\*Refactorización 1: Eliminación de código duplicado en el cálculo de macros y alérgenos (`BolPersonalizado.java` y `PlatoFijo.java`)\*\*

&#x20; - \*\*Ubicación:\*\* `src/main/java/com/eatfit/model/BolPersonalizado.java` y `src/main/java/com/eatfit/model/PlatoFijo.java`.

&#x20; - \*\*Problema identificado:\*\* Ambas clases repiten exactamente los mismos 5 métodos iterativos (`getCaloriasTotales()`, `getProteinasTotales()`, `getCarbohidratosTotales()`, `getGrasasTotales()` y `getAlergenosAcumulados()`) recorriendo sus respectivas listas de `LineaBol`.

&#x20; - \*\*Propuesta de solución:\*\* Centralizar la lógica de agregación en `CalculadoraNutricionalService` (o extraer una interfaz/clase base común) para eliminar la duplicidad y cumplir el principio DRY (\*Don't Repeat Yourself\*), facilitando el mantenimiento si se añaden nuevos nutrientes en el futuro.



\- \[ ] \*\*Refactorización 2: Descomposición del método transaccional largo en `ComandaDAOImpl.java`\*\*

&#x20; - \*\*Ubicación:\*\* `src/main/java/com/eatfit/dao/ComandaDAOImpl.java` (método `saveConDescuentoStock(Comanda)`).

&#x20; - \*\*Problema identificado:\*\* El método supera las 140 líneas de longitud al concentrar 6 responsabilidades distintas en un mismo bloque (agrupación de consumo, bloqueo `FOR UPDATE`, descuento de stock, inserción de cabecera, inserción de boles y agrupación de platos fijos), dificultando su lectura y depuración.

&#x20; - \*\*Propuesta de solución:\*\* Extraer cada fase transaccional a métodos privados cohesivos y bien nombrados (`calcularConsumoTotal`, `verificarYBloquearStock`, `descontarStockBatch`, `insertarCabeceraComanda`, `insertarBolesPersonalizados`, `insertarPlatosFijosAgrupados`) recibiendo la misma `Connection` transaccional.



\---



\## 3. Candidatos para el Anexo IV — Optimización (Apartado 3.6)



\- \[ ] \*\*Optimización 1: Resolución del problema de consultas N+1 al cargar alérgenos de ingredientes (`IngredienteDAOImpl.java`)\*\*

&#x20; - \*\*Ubicación:\*\* `src/main/java/com/eatfit/dao/IngredienteDAOImpl.java` (métodos `findAll()` y `findAllActivos()`).

&#x20; - \*\*Problema de rendimiento detectado:\*\* Dentro del bucle `while (rs.next())` se ejecuta `alergenoDAO.findByIngredienteId(ing.getIdIngrediente())` por cada ingrediente del catálogo. Esto abre, ejecuta y cierra una conexión MySQL independiente por cada fila (\*N+1 queries\*), penalizando el tiempo de arranque de la carta (`RNF-04`).

&#x20; - \*\*Propuesta de solución:\*\* Implementar en `AlergenoDAO` un método `Map<Integer, List<Alergeno>> findAllAgrupadosPorIngrediente()` que recupere todas las asociaciones en una única consulta `JOIN` y asignar los alérgenos en memoria en tiempo $O(1)$.



\- \[ ] \*\*Optimización 2: Carga masiva de recetas base y alérgenos en `PlatoFijoDAOImpl.java`\*\*

&#x20; - \*\*Ubicación:\*\* `src/main/java/com/eatfit/dao/PlatoFijoDAOImpl.java` (métodos `findAll()` y `findAllDisponibles()`).

&#x20; - \*\*Problema de rendimiento detectado:\*\* Por cada plato fijo recuperado, se lanza una consulta SQL adicional en `cargarIngredientesBase(...)` y, dentro de ella, otra consulta por cada ingrediente para obtener sus alérgenos.

&#x20; - \*\*Propuesta de solución:\*\* Precargar los ingredientes activos (con sus alérgenos ya resueltos) en un `Map<Integer, Ingrediente>` en memoria y reconstruir las recetas de todos los platos fijos mediante una única consulta sobre `plato\_fijo\_ingredientes`.

