# Plan y diseño de pruebas automatizadas: EatFit Restaurant

## 1. Funcionalidades seleccionadas

Se han elegido tres funcionalidades. Son las que concentran las reglas de negocio de la aplicación y en las que un fallo tendría más impacto para el cliente o el restaurante.

| # | Funcionalidad | Clases probadas | Motivo de la elección |
|---|---|---|---|
| F1 | **Crear bol personalizado** | `BolPersonalizado`, `LineaBol`, `CalculadoraNutricionalService`, `BolBuilderController` | Es la funcionalidad principal del kiosco. Calcula precio, calorías y alérgenos, y un error aquí afecta a la salud del cliente (alérgenos) y a la facturación. |
| F2 | **Enviar comanda a cocina y controlar stock** | `ComandaService`, `Comanda`, `PlatoFijo` | Decide qué se puede vender. Un fallo permitiría pedir platos sin ingredientes o mandar a cocina pedidos vacíos. |
| F3 | **Acceso del administrador** | `AuthService` | Protege el panel de gestión. Un fallo dejaría entrar sin contraseña o permitiría ataques de fuerza bruta. |

## 2. Reglas de negocio y comportamiento esperado

### F1 · Crear bol personalizado
| Regla | Comportamiento esperado |
|---|---|
| Máximo **8 ingredientes** distintos por bol | Al intentar añadir un 9º ingrediente distinto se lanza `IllegalStateException` y el bol no cambia. |
| Cada ingrediente lleva entre **1 g y 500 g** | Fuera del rango se lanza `IllegalArgumentException` y el bol no cambia. |
| Un ingrediente **no se duplica** | Si se añade uno que ya está en el bol, se actualizan sus gramos y no se crea otra línea. |
| Precio = **2,50 €** (recipiente) + (gramos/100 × precio por 100 g) de cada ingrediente | Un bol vacío cuesta 2,50 €. |
| Nutrientes = gramos/100 × valor por 100 g | Los valores negativos o 0 dan 0. |
| Alérgenos = unión **sin repetidos** de los de cada ingrediente | Se informan todos, una sola vez cada uno. |
| Aviso de volumen elevado si el bol pesa **> 1000 g** o tiene **> 1500 kcal** (umbrales estrictos) | Con exactamente 1000 g o 1500 kcal no hay aviso. El aviso se retira al bajar del umbral. |
| Solo se añade un ingrediente **activo** con **stock ≥ gramos** pedidos | En otro caso se lanza `IllegalStateException`. |
| El creador de boles se cierra si hay **más de 10 ingredientes agotados** | Con 10 sigue abierto; con 11 se cierra. |

### F2 · Enviar comanda y controlar stock
| Regla | Comportamiento esperado |
|---|---|
| No se envía una comanda **nula** ni **vacía** (sin boles ni platos) | Se lanza `IllegalArgumentException` y no se toca la base de datos. |
| Ningún bol de la comanda puede superar los 8 ingredientes | Se lanza `IllegalStateException` antes de guardar. |
| El guardado y el descuento de stock son **una sola transacción** | Si el DAO hace *rollback*, el servicio devuelve `false`. |
| Un plato fijo se puede pedir solo si está **activo en carta** y **todos** sus ingredientes están activos y tienen stock para la receta | Si falta stock, el plato aparece "Agotado" y se indica qué ingrediente falta. Vuelve solo cuando se repone el stock. |
| Cambiar estado, cancelar u ocultar comandas requiere id o mesa > 0 y un estado no vacío | Si no se cumple, devuelve `false` sin tocar la base de datos. |

### F3 · Acceso del administrador
| Regla | Comportamiento esperado |
|---|---|
| La contraseña se valida contra su **hash BCrypt** | Solo entra la contraseña exacta. Distingue mayúsculas y minúsculas. |
| **3 fallos seguidos** bloquean el acceso **60 s** | Durante el bloqueo se rechaza incluso la contraseña correcta. |
| Un acceso correcto **pone a 0** el contador de fallos | — |
| Usuario o contraseña vacíos o nulos cuentan como fallo | No se consulta la base de datos. |

## 3. Estrategia y herramientas

- **JUnit 5** (`junit-jupiter` 5.10.2), con `@Nested` para agrupar los casos por tipo, `@ParameterizedTest` para probar varios valores límite de una vez y `@DisplayName` con el ID de cada caso.
- **Sin base de datos.** Los servicios ya reciben los DAO por constructor, así que en las pruebas se inyectan DAO falsos en memoria (`src/test/java/com/eatfit/support/FakeDAOs.java`). Las pruebas son rápidas (menos de 1 s), repetibles y no modifican MySQL.
- Los datos de prueba (`DatosPrueba.java`) usan valores redondos para que el resultado esperado se pueda calcular a mano. Por ejemplo, 200 g de pollo a 165 kcal por 100 g dan 330 kcal.
- **Ejecución:** `mvn test`. El informe se genera en `target/surefire-reports/`.

| Archivo de prueba | Funcionalidad | Casos |
|---|---|---|
| `model/BolPersonalizadoTest.java` | F1 | CP01–CP16 |
| `service/CalculadoraNutricionalServiceTest.java` | F1 | CP17–CP24 |
| `controller/BolBuilderControllerTest.java` | F1 | CP25–CP32 |
| `model/PlatoFijoDisponibilidadTest.java` | F2 | CP33–CP41 |
| `service/ComandaServiceTest.java` | F2 | CP42–CP59 |
| `service/AuthServiceTest.java` | F3 | CP60–CP71 |

## 4. Tabla de casos de prueba

La columna **Origen** indica si el caso lo diseñé yo (**Propio**) o lo propuso la IA y lo acepté tras revisarlo (**IA**).

| ID | Funcionalidad | Tipo | Entrada / situación | Resultado esperado | Origen |
|---|---|---|---|---|---|
| CP01 | Crear bol | Positiva | Añadir 200 g de pollo a un bol vacío | El bol tiene 1 línea de 200 g | Propio |
| CP02 | Crear bol | Positiva | 200 g de pollo + 150 g de quinoa | 510 kcal; 68,6 g proteína; 31,95 g carbohidratos; 10,05 g grasas | Propio |
| CP03 | Crear bol | Positiva | 200 g de pollo (2,40 €) + 150 g de quinoa (1,20 €) | Precio 6,10 € (incluye 2,50 € del recipiente) | Propio |
| CP04 | Crear bol | Positiva | Eliminar un ingrediente que está en el bol | Devuelve `true` y el bol queda vacío | Propio |
| CP05 | Crear bol | Positiva | Dos ingredientes con gluten, uno de ellos también con sésamo | Alérgenos = {Gluten, Sésamo}, sin repetidos | Propio |
| CP06 | Crear bol | Negativa | Ingrediente nulo | `IllegalArgumentException`; el bol no cambia | Propio |
| CP07 | Crear bol | Negativa | Gramos = 0, −1, −100, 501 o 1000 | `IllegalArgumentException`; el bol no cambia | Propio |
| CP08 | Crear bol | Negativa | Añadir un 9º ingrediente distinto | `IllegalStateException` con el límite (8) en el mensaje; siguen 8 | Propio |
| CP09 | Crear bol | Negativa | Eliminar un ingrediente que no está, o nulo | Devuelve `false`; el bol no cambia | Propio |
| CP10 | Crear bol | Límite | Gramos = 1, 2, 499 o 500 | Se aceptan | Propio |
| CP11 | Crear bol | Límite | Añadir el 8º ingrediente | Se acepta (límite exacto) | Propio |
| CP12 | Crear bol | Límite | Bol vacío | 0 kcal, precio 2,50 € y sin alérgenos | Propio |
| CP13 | Crear bol | Positiva (duplicado) | Añadir pollo 100 g y después pollo 250 g | Una sola línea, de 250 g | Propio |
| CP14 | Crear bol | Límite (duplicado) | Bol lleno (8) y se cambian los gramos de un ingrediente que ya está | Se permite; siguen 8 ingredientes | IA |
| CP15 | Crear bol | Negativa (duplicado) | Ingrediente ya presente con 120 g y se pide cambiarlo a 600 g | Excepción; se mantienen los 120 g | IA |
| CP16 | Crear bol | Límite | Bol lleno: se elimina uno y se añade otro | Se permite; total 8 | IA |
| CP17 | Crear bol (nutrición) | Positiva | 165 kcal por 100 g × 200 g; 100 × 1 g; 100 × 500 g… | 330; 1; 500… | Propio |
| CP18 | Crear bol (nutrición) | Negativa | Gramos 0 o −50; valor por 100 g 0 o −10 | Devuelve 0 (nunca negativo) | Propio |
| CP19 | Crear bol (nutrición) | Negativa | Resumen de macros de un bol o plato nulo | Mapa con las 4 claves a 0, sin excepción | Propio |
| CP20 | Crear bol (nutrición) | Positiva | Resumen de macros de un bol con 200 g de pollo | 330 kcal y 62 g de proteína | Propio |
| CP21 | Crear bol (aviso de volumen) | Límite | 1000 g exactos, y después 1001 g | Sin aviso con 1000 g; aviso con 1001 g | Propio |
| CP22 | Crear bol (aviso de volumen) | Límite | 1500 kcal exactas, y después 1500,3 kcal | Sin aviso con 1500 kcal; aviso con 1500,3 kcal | Propio |
| CP23 | Crear bol (aviso de volumen) | Positiva | Bol con 1768 kcal del que se quita el ingrediente | El aviso desaparece | IA |
| CP24 | Crear bol (aviso de volumen) | Límite | Bol nulo o vacío | Sin aviso | Propio |
| CP25 | Crear bol (controlador) | Positiva | Añadir 200 g de pollo con stock suficiente | 1 ingrediente; precio 4,90 € | Propio |
| CP26 | Crear bol (controlador) | Negativa | Pedir 100 g de aguacate con 80 g de stock | `IllegalStateException` con el nombre del ingrediente; no se añade | Propio |
| CP27 | Crear bol (controlador) | Límite | Stock de 120 g: pedir 120 g y pedir 121 g | 120 g se acepta; 121 g se rechaza | Propio |
| CP28 | Crear bol (controlador) | Negativa | Ingrediente desactivado por el administrador | `IllegalStateException` | Propio |
| CP29 | Crear bol (controlador) | Negativa | Ingrediente nulo | `IllegalArgumentException` | Propio |
| CP30 | Crear bol (controlador) | Negativa | Stock 0 g y se piden 0 g | Rechazado (`IllegalStateException`) | IA |
| CP31 | Crear bol (controlador) | Positiva | "Nuevo bol" después de añadir ingredientes | 0 ingredientes; precio 2,50 € | Propio |
| CP32 | Crear bol (controlador) | Límite | 10 ingredientes agotados, y después 11 | Creador abierto con 10; cerrado con 11 | Propio |
| CP33 | Disponibilidad de platos | Positiva | Plato activo en carta con stock de toda la receta | Se puede pedir; no falta nada | Propio |
| CP34 | Disponibilidad de platos | Negativa | Stock de pollo = 0 | No se puede pedir; falta "Pechuga de Pollo" | Propio |
| CP35 | Disponibilidad de platos | Límite | Receta de 140 g: stock de 140 g y de 139 g | Disponible con 140 g; agotado con 139 g | Propio |
| CP36 | Disponibilidad de platos | Negativa (no permitida) | Plato retirado de la carta por el admin, con stock | No se puede pedir | Propio |
| CP37 | Disponibilidad de platos | Límite | Plato sin ingredientes en la receta | No se puede pedir | Propio |
| CP38 | Disponibilidad de platos | Positiva | Stock 0 y después se repone | Vuelve a estar disponible solo | IA |
| CP39 | Disponibilidad de platos | Negativa | Ingrediente desactivado aunque tenga stock | No se puede pedir; falta "Quinoa" | IA |
| CP40 | Disponibilidad de platos | Negativa | Faltan dos ingredientes | Se listan los dos | IA |
| CP41 | Disponibilidad de platos | Negativa | Receta con ingrediente nulo, 0 g o −5 g | Se ignoran; la receta queda vacía | Propio |
| CP42 | Enviar comanda | Positiva | Comanda de la mesa 5 con un bol válido | Devuelve `true`; se llama una vez a la transacción del DAO | Propio |
| CP43 | Enviar comanda | Positiva | Comanda solo con platos fijos | Devuelve `true` | Propio |
| CP44 | Enviar comanda | Negativa | Comanda nula | `IllegalArgumentException`; no se guarda | Propio |
| CP45 | Enviar comanda | Negativa | Comanda sin boles ni platos | `IllegalArgumentException` ("vacía"); no se guarda | Propio |
| CP46 | Enviar comanda | Negativa | Comanda con las listas a `null` | Se trata como vacía, sin `NullPointerException` | IA |
| CP47 | Enviar comanda | Negativa (no permitida) | Bol con 9 líneas metidas saltándose el modelo | `IllegalStateException`; no se guarda | Propio |
| CP48 | Enviar comanda | Negativa (excepcional) | La transacción de la BD hace *rollback* (stock insuficiente en ese momento) | Devuelve `false` | Propio |
| CP49 | Enviar comanda | Positiva | Bol (6,10 €) + plato fijo (9,50 €) | Total 15,60 € | Propio |
| CP50 | Enviar comanda | Negativa | Añadir un bol o plato nulo | Se ignoran; la comanda sigue vacía | IA |
| CP51 | Validar stock | Positiva | Bol con stock suficiente | Válido | Propio |
| CP52 | Validar stock | Negativa | Stock de 199 g para una línea de 200 g | No válido | Propio |
| CP53 | Validar stock | Límite | Stock de 200 g para una línea de 200 g | Válido | Propio |
| CP54 | Validar stock | Negativa | Plato fijo nulo | No se puede pedir | Propio |
| CP55 | Validar stock | Límite | Bol nulo, bol con 8 líneas y bol con 9 líneas | Válido, válido y no válido | Propio |
| CP56 | Validar stock | Negativa | Se desactiva el ingrediente después de meterlo en el bol | No válido | IA |
| CP57 | Gestionar comandas | Negativa (no permitida) | id o mesa = 0 o −1 al cambiar estado, cancelar u ocultar | Devuelve `false`; 0 accesos a la BD | Propio |
| CP58 | Gestionar comandas | Negativa | Estado nulo, "", "   " o tabulador | Devuelve `false`; 0 accesos a la BD | Propio |
| CP59 | Gestionar comandas | Positiva | Estado "  LISTA  " | Se guarda "LISTA" | IA |
| CP60 | Acceso admin | Positiva | Usuario y contraseña correctos | Acceso concedido; 0 fallos | Propio |
| CP61 | Acceso admin | Positiva | Usuario "  admin  " con espacios | Acceso concedido | IA |
| CP62 | Acceso admin | Negativa | Contraseña incorrecta | Acceso denegado; 1 fallo | Propio |
| CP63 | Acceso admin | Negativa | Usuario inexistente | Acceso denegado; 1 fallo | Propio |
| CP64 | Acceso admin | Negativa | Usuario o contraseña nulos, vacíos o con solo espacios | Acceso denegado; 1 fallo; no se consulta la BD | Propio |
| CP65 | Acceso admin | Negativa | "admin1234" en lugar de "Admin1234" | Acceso denegado | IA |
| CP66 | Acceso admin | Límite | 2 fallos, y después un 3º | Sin bloqueo con 2; bloqueo de 1–60 s con 3 | Propio |
| CP67 | Acceso admin | Negativa (no permitida) | Contraseña correcta durante el bloqueo | `IllegalStateException` ("bloqueado") | Propio |
| CP68 | Acceso admin | Positiva | 2 fallos, un acierto y un fallo | Sin bloqueo; contador = 1 | Propio |
| CP69 | Acceso admin | Límite | Termina el bloqueo de 60 s | Vuelve a dejar entrar; quedan 0 s | IA |
| CP70 | Acceso admin | Negativa (excepcional) | Hash corrupto guardado en la BD | Acceso denegado, sin excepción; cuenta como fallo | IA |
| CP71 | Acceso admin | Negativa | Escribir el propio hash como contraseña | Acceso denegado | IA |

**Resumen por tipo:** 21 positivas, 34 negativas y 16 de límite (17 de ellos propuestos por la IA), en total **71 casos**. Como varios casos son parametrizados, JUnit hace **92 ejecuciones**.

## 5. Cobertura de las situaciones pedidas

| Situación | Casos |
|---|---|
| Entradas válidas e inválidas | CP01–CP03, CP06, CP07, CP17, CP18, CP26, CP62 |
| Campos vacíos o valores nulos | CP06, CP09, CP19, CP24, CP29, CP44–CP46, CP50, CP54, CP58, CP64 |
| Valores mínimos y máximos | CP10, CP11, CP21, CP22, CP27, CP32, CP35, CP53, CP55, CP66 |
| Datos duplicados | CP05, CP13–CP15 |
| Operaciones no permitidas | CP08, CP28, CP36, CP47, CP57, CP67 |
| Situaciones excepcionales de la aplicación | CP34, CP38–CP40, CP48 (*rollback*), CP69 (fin de bloqueo), CP70 (hash corrupto) |

## 6. Uso de la IA para proponer casos adicionales

Después de diseñar los casos propios, se pidió a la IA (Claude) que revisara el código de las tres funcionalidades y propusiera casos que se hubieran pasado por alto. Se revisó cada propuesta.

### 6.1 Propuestas aceptadas (17 casos)
| Propuesta | Caso | Por qué se acepta |
|---|---|---|
| Con el bol lleno, ¿se puede seguir editando un ingrediente ya añadido? | CP14 | Es un caso real del kiosco: el cliente con 8 ingredientes quiere ajustar los gramos. Un fallo bloquearía la edición. |
| Actualizar un duplicado con gramos inválidos, ¿corrompe la línea? | CP15 | Comprueba que la validación ocurre antes de modificar el dato. |
| Eliminar un ingrediente libera hueco | CP16 | Completa el ciclo lleno → quitar → añadir. |
| El aviso de volumen desaparece al bajar del umbral | CP23 | Se corrigió un fallo así en la interfaz; la prueba evita que vuelva a aparecer. |
| Stock 0 con 0 g | CP30 | Combina dos entradas inválidas a la vez. |
| Reposición de stock | CP38 | La regla dice que la disponibilidad se recupera sola. |
| Ingrediente desactivado con stock | CP39, CP56 | El stock no basta: un ingrediente desactivado también bloquea. |
| Varios ingredientes agotados | CP40 | El detalle del admin ("Ver detalle") debe mostrarlos todos. |
| Listas nulas en la comanda | CP46 | Protege frente a un `NullPointerException`. |
| Añadir elementos nulos a la comanda | CP50 | Entrada nula. |
| Estado con espacios | CP59 | Evita guardar estados distintos por culpa de espacios. |
| Usuario con espacios / mayúsculas en la contraseña | CP61, CP65 | Errores típicos de teclado en el login. |
| Fin del bloqueo | CP69 | Sin esta prueba no se sabe si el bloqueo termina alguna vez. |
| Hash corrupto / usar el hash como contraseña | CP70, CP71 | Seguridad: la app no debe romperse ni aceptar el hash como contraseña. |

### 6.2 Propuestas descartadas
| Propuesta de la IA | Motivo del descarte |
|---|---|
| Pruebas de integración contra MySQL (transacción real de descuento de stock) | Harían que `mvn test` dependiera de una base de datos arrancada. Se cubre con el doble del DAO (CP42, CP48), y la transacción se probó a mano con la aplicación. |
| Pruebas automáticas de la interfaz Swing (pulsar botones con `Robot`) | Son frágiles y lentas. La interfaz se verificó a mano durante el desarrollo. |
| Varios hilos haciendo login a la vez | `AuthService` ya usa `synchronized`. Una prueba de concurrencia no sería determinista y fallaría al azar. |
| Dos ingredientes nuevos sin guardar (ambos con id 0) se tratan como el mismo | En la aplicación todos los ingredientes vienen de la BD con id único, así que la situación no puede darse. Queda anotado como limitación conocida. |
| Esperar 60 segundos reales para el desbloqueo | Ralentizaría la batería. Se simula el paso del tiempo (CP69). |
| Llamar directamente a la API de Gemini | Depende de internet y de una clave privada, y no es lógica propia de la aplicación. |

## 7. Resultados de la ejecución

```
mvn test
Tests run: 92, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Los 71 casos (92 ejecuciones) pasan. Las pruebas no encontraron ningún error en las reglas de negocio.

**Observaciones de diseño confirmadas por las pruebas:**
- Volver a añadir un ingrediente **sustituye** sus gramos y no los suma (CP13). Es lo que espera la pantalla del creador de boles, que trabaja con una cantidad por ingrediente.
- La validación de stock del servicio se hace bol a bol. Si dos boles de la misma comanda piden el mismo ingrediente, lo que garantiza que no se venda más stock del que hay es la transacción del DAO, que hace *rollback* (CP48).

## 8. Bloque 2: Mockito y cobertura con JaCoCo

| Archivo | Contenido |
|---|---|
| `src/test/java/com/eatfit/service/AsistenteIAServiceMockitoTest.java` | MK01–MK09. API de Gemini simulada: respuesta correcta, error 500, timeout, JSON vacío o mal formado y BD caída. |
| `src/test/java/com/eatfit/controller/KioscoControllerMockitoTest.java` | MK10–MK19. Envío, rechazo y cancelación de comandas con `ComandaService` simulado. MK19 usa el servicio real, sin mock. |
| `src/test/java/com/eatfit/service/CatalogoServiceMockitoTest.java` | MK20–MK28. Con datos inválidos nunca se escribe en la BD (`verify(..., never())`). |
| `src/test/java/com/eatfit/controller/AdminControllerMockitoTest.java` | MK29–MK35. Sin sesión no se puede gestionar nada (`verifyNoInteractions`). |
| `src/test/java/com/eatfit/controller/BolBuilderControllerTest.java` | CP72–CP75, añadidos tras el análisis de JaCoCo. |
| `src/test/resources/config.properties` | Configuración solo para las pruebas, con una clave de Gemini ficticia. |

Al ejecutar `mvn clean test` se lanzan las 132 pruebas y se genera `target/site/jacoco/index.html`.
Cobertura de la lógica de negocio (paquetes model, service y controller): instrucciones del **34 % al 70 %** y ramas del **37 % al 62 %**.
Las capturas del informe están en `docs/img/jacoco_*.png`.

## 9. Bloques 3 y 4: depuración, análisis estático, integración y seguridad

El detalle completo (los 7 pasos de la depuración, las fichas de cada hallazgo y el registro de uso de IA) está en `docs/Documento_de_Pruebas_y_Detección_de_Errores.docx`, puntos 3, 4 y 5.

### 9.1 Casos nuevos

| ID | Clase | Qué comprueba |
|---|---|---|
| CP76 | `KioscoControllerStockAcumuladoTest` | Una segunda ración de un plato sin stock para ambas se rechaza, con un aviso que nombra el ingrediente (DEF-01). |
| CP77 | `KioscoControllerStockAcumuladoTest` | Un bol y un plato que comparten ingrediente suman su consumo (DEF-01). |
| CP78 | `KioscoControllerStockAcumuladoTest` | Con stock suficiente se aceptan las dos raciones (la corrección no es demasiado estricta). |
| CP79 | `KioscoControllerStockAcumuladoTest` | Quitar una ración de la comanda libera su stock. |
| CP80 | `KioscoControllerStockAcumuladoTest` | Dos boles con el mismo ingrediente suman su consumo (DEF-01). |
| MK36 | `AsistenteIAServiceMockitoTest` | La clave de Gemini viaja en la cabecera `x-goog-api-key` y no en la URL (AUD-01, con `ArgumentCaptor`). |
| IT01 | `ComandaMySQLIntegracionTest` | Enviar una comanda la guarda y descuenta exactamente el stock en MySQL. |
| IT02 | `ComandaMySQLIntegracionTest` | Sin stock suficiente se hace *rollback*: no se guarda nada ni cambia el stock. |
| IT03 | `ComandaMySQLIntegracionTest` | Cancelar una comanda pendiente repone el stock; la segunda cancelación se rechaza. |
| IT04 | `ComandaMySQLIntegracionTest` | Login real con BCrypt; `' OR '1'='1` no permite entrar. |

Las pruebas de integración usan una base de datos aparte (`eatfit_test`) que se crea y se borra en cada ejecución. Si no hay MySQL, se omiten.

### 9.2 Error real corregido (DEF-01)

El kiosco validaba el stock ración a ración y no para la comanda entera. Por eso dejaba añadir dos raciones cuando solo había stock para una, y la comanda completa fallaba al enviarla a cocina. CP76, CP77 y CP80 fallaban antes de la corrección. Se corrigió en `KioscoController.validarStockAcumulado` y en el aviso de P04.

### 9.3 Análisis estático (SpotBugs)

Se pasó de 40 avisos a 15, todos revisados:

- **Corregidos:**
  - SA-01: objeto inútil en `ComandaDAOImpl`.
  - SA-02: lista interna expuesta en `KioscoController`.
  - SA-03: ramas duplicadas en P08.
  - SA-04: `switch` sin `default` en `MainFrame`.
- **Excluidos con justificación en `spotbugs-exclude.xml`:** las referencias compartidas de las vistas (MVC) y el `\n` del prompt de Gemini.

### 9.4 Auditoría de seguridad

| ID | Problema | Gravedad | Estado |
|---|---|---|---|
| AUD-01 | Clave de Gemini en la URL | Media | Corregido (MK36) |
| AUD-02 | Cuerpo de error de la API en el log | Baja | Corregido (MK02) |
| AUD-03 | Detalle técnico de la excepción mostrado al cliente en P06 | Baja | Corregido |
| AUD-04 | Administrador por defecto `admin`/`1234` | Alta | Recomendación |
| AUD-05 | Bloqueo por intentos fallidos solo en memoria | Baja | Aceptado |
| AUD-06 | El aviso de stock muestra cantidades exactas | Baja | Aceptado |
| AUD-07 | Usuario `root` de MySQL en la configuración de ejemplo | Media | Recomendación |
| AUD-08 | jBCrypt 0.4 sin mantenimiento | Baja | Aceptado |

Falsos positivos: inyección SQL (todo usa `PreparedStatement`), secretos en el repositorio (solo hay textos de ejemplo) e inyección de prompt (la IA solo devuelve texto).

### 9.5 Resultado final

```
mvn clean test
Tests run: 142, Failures: 0, Errors: 0, Skipped: 4   (integración omitida sin MySQL)
BUILD SUCCESS

mvn test -Dtest=ComandaMySQLIntegracionTest -Dtest.db.password=****
Tests run: 4, Failures: 0, Errors: 0, Skipped: 0
```

Cobertura de la lógica de negocio: **72 % de instrucciones y 64 % de ramas**.
