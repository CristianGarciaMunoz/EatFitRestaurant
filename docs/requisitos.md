# EatFit Restaurant - Requisitos, Reglas de Negocio y Casos Límite

## 6.4. Requisitos funcionales

### Módulo 1: Control de Acceso y Modo de Operación
* **RF-01 - Autenticación de Administración:** El sistema permitirá exclusivamente al personal o administrador autenticarse (mediante credenciales o PIN de seguridad) para acceder al panel privado de gestión de la base de datos y configuración del restaurante.
* **RF-02 - Modo Cliente de Mesa (Autoservicio):** El sistema mantendrá la interfaz de la tablet en un modo interactivo de consulta y comanda directa, permitiendo a cualquier cliente realizar pedidos de forma inmediata sin necesidad de registro previo ni inicio de sesión.

### Módulo 2: Catálogo de Alimentos e Ingredientes
* **RF-03 - Mantenimiento de alimentos:** El sistema permitirá al Administrador dar de alta, modificar, consultar y dar de baja (CRUD) los alimentos e ingredientes del catálogo.
* **RF-04 - Registro de valores nutricionales:** El sistema permitirá asociar a cada ingrediente del catálogo su información nutricional exacta (calorías, gramos de proteína, carbohidratos y grasas) expresada por cada 100g.
* **RF-05 - Etiquetado de alérgenos:** El sistema permitirá registrar y gestionar la presencia de alérgenos oficialmente reconocidos en cada ingrediente.

### Módulo 3: Platos Fijos de la Carta
* **RF-06 - Consulta de la carta de platos fijos:** El sistema permitirá al cliente explorar la lista de platos predefinidos por el restaurante desde la tablet.
* **RF-07 - Gestión de platos fijos:** El sistema permitirá al Administrador crear, editar y retirar platos fijos del menú, especificando su nombre, descripción, precio e ingredientes que lo componen.
* **RF-08 - Desglose nutricional de platos fijos:** El sistema mostrará de forma transparente el total acumulado de calorías, macronutrientes y presencia de alérgenos para cada plato fijo de la carta.

### Módulo 4: Diseñador de Platos Personalizados
* **RF-09 - Configuración de boles a medida:** El sistema permitirá al cliente diseñar un plato desde cero seleccionando de forma interactiva una combinación de ingredientes disponibles en el catálogo.
* **RF-10 - Selección de pesaje exacto:** El sistema permitirá al cliente definir la cantidad exacta en gramos ($g$) para cada ingrediente añadido al bol personalizado.
* **RF-11 - Límite de ingredientes por plato:** El sistema restringirá la selección de un bol personalizado a un máximo de 8 ingredientes por plato, notificando al usuario en pantalla si intenta superar esta cantidad.

### Módulo 5: Cálculo y Muestreo Nutricional Dinámico
* **RF-12 - Recálculo dinámico en tiempo real:** El sistema calculará y actualizará instantáneamente el total de calorías y macronutrientes (proteínas, carbohidratos y grasas) a medida que el cliente añada, elimine o modifique los gramos de algún ingrediente.
* **RF-13 - Advertencia automática de alérgenos:** El sistema informará al cliente en tiempo real sobre los alérgenos acumulados en el plato según los ingredientes seleccionados.

### Módulo 6: Inventario y Control de Stock
* **RF-14 - Gestión de stock de ingredientes:** El sistema permitirá al Administrador consultar y actualizar el volumen de existencias disponibles de cada alimento en el almacén.
* **RF-15 - Deshabilitación por falta de stock:** El sistema deshabilitará e impedirá automáticamente la selección en la tablet de aquellos ingredientes cuyo stock sea nulo o insuficiente para una ración.

### Módulo 7: Asistente Nutricional con Inteligencia Artificial
* **RF-16 - Consulta al Asistente Nutricional:** El sistema dispondrá de un canal de chat interactivo en la tablet donde el cliente podrá formular preguntas o solicitar asesoramiento en lenguaje natural sobre la carta.
* **RF-17 - Recomendaciones basadas en menú y objetivos:** El sistema generará sugerencias de platos o combinaciones de ingredientes basándose en la información de la base de datos y los objetivos específicos expresados por el cliente (ej. *"Sugiéreme un bol para cenar con alto contenido en proteína"*).

### Módulo 8: Gestión de Comandas y Pedidos de Mesa
* **RF-18 - Generación de comanda:** El sistema permitirá incorporar platos fijos o boles personalizados a la comanda actual de la mesa.
* **RF-19 - Envío y confirmación de pedido:** El sistema mostrará el resumen detallado del pedido (con desglose del precio y métricas nutricionales totales) y permitirá su confirmación para enviarlo directamente al sistema central del restaurante.

---

## 6.5. Requisitos no funcionales

### 1. Usabilidad
* **RNF-01 - Interfaz táctil e intuitiva:** La interfaz del "Modo Cliente" estará optimizada para pantallas táctiles, empleando botones de dimensiones adecuadas, navegación clara e iconografía comprensible, de modo que cualquier cliente pueda realizar un pedido o personalizar un bol en menos de 3 minutos sin necesidad de formación previa.
* **RNF-02 - Claridad nutricional visual:** La información nutricional (calorías y macronutrientes) y las advertencias de alérgenos se mostrarán con contraste visual destacado y formato tipográfico legible a distancia de mesa.

### 2. Rendimiento
* **RNF-03 - Tiempo de respuesta en recálculo dinámico:** El motor de cálculo nutricional en Java deberá actualizar los valores totales de calorías y macronutrientes en pantalla en un tiempo inferior a 200 milisegundos tras la modificación del pesaje o selección de un ingrediente.
* **RNF-04 - Tiempo de carga de la carta:** La carga inicial de la carta de platos fijos y del catálogo de ingredientes desde la base de datos local no superará los 2 segundos.

### 3. Seguridad
* **RNF-05 - Autenticación y cifrado de credenciales de administración:** El acceso al Módulo de Administración estará protegido mediante credenciales o PIN de acceso. Las claves no se almacenarán en texto plano en la base de datos, utilizándose funciones de hash seguras (ej. BCrypt / SHA-256).
* **RNF-06 - Aislamiento del Modo Cliente:** El sistema impedirá que los clientes puedan acceder a las funciones de administración, archivos de configuración o salir de la aplicación desde la tablet de mesa.

### 4. Mantenibilidad y Arquitectura
* **RNF-07 - Estricta separación arquitectónica (MVC):** El código fuente de la aplicación estará desacoplado bajo el patrón Modelo-Vista-Controlador, asegurando que la lógica de cálculo nutricional y acceso a datos sea totalmente independiente de la interfaz gráfica elegida.
* **RNF-08 - Código documentado y estándares de limpieza:** El proyecto seguirá las convenciones estándar de nomenclatura Java, manteniendo una estructura de paquetes lógica y documentación en código para facilitar su mantenibilidad y evaluación académica.

### 5. Disponibilidad y Tolerancia a Fallos
* **RNF-09 - Modo degradado ante fallos de IA:** Si la API externa del Asistente de Inteligencia Artificial no estuviera disponible o sufriera cortes de red, la aplicación continuará funcionando al 100% para las consultas de la carta, diseño de boles y envío de comandas, mostrando un mensaje informativo amigable en el módulo de chat.
* **RNF-10 - Manejo de excepciones y persistencia:** Ante errores imprevistos (fallos de conexión con la base de datos, datos nulos), el sistema capturará las excepciones de forma controlada sin provocar el cierre abrupto (*crash*) de la aplicación en la tablet.

### 6. Portabilidad y Adaptabilidad
* **RNF-11 - Adaptación de pantalla (Responsive/Tablet):** La interfaz gráfica se adaptará correctamente a resoluciones estándar de tablets de restaurante (formatos 16:9 y 16:10 en orientación horizontal).

---

## 6.6. Reglas de negocio

| ID | Nombre de la Regla | Descripción y Condición Lógica |
| :--- | :--- | :--- |
| **RN-01** | Límite de ingredientes en boles personalizados | Un plato personalizado no podrá contener más de 8 ingredientes distintos. Si el cliente intenta añadir un noveno ingrediente, la interfaz bloqueará la acción y mostrará un aviso. |
| **RN-02** | Rango de pesaje por ingrediente | Toda adición de ingrediente a un bol personalizado requiere fijar una cantidad en gramos mayor a cero y con un límite máximo de 500 gramos por ración individual para evitar saturación física del recipiente. |
| **RN-03** | Inhabilitación por falta de stock | Si un ingrediente cuenta con un stock registrado igual o menor a cero (o inferior a la ración mínima requerida), la aplicación deshabilitará su selección en el creador de boles. Si un plato fijo incluye un ingrediente agotado, dicho plato se mostrará automáticamente como "No disponible". |
| **RN-04** | Cálculo nutricional lineal y proporcional | Los valores totales de calorías y macronutrientes (proteínas, carbohidratos, grasas) del plato deben calcularse sumando de forma lineal el aporte de cada ingrediente. |
| **RN-05** | Propagación obligatoria de alérgenos | Si al menos uno de los ingredientes seleccionados en un plato (fijo o personalizado) contiene un alérgeno catalogado, el plato en su conjunto heredará y mostrará obligatoriamente la advertencia visual de dicho alérgeno. |
| **RN-06** | Inmutabilidad de comandas enviadas | Una vez que un pedido ha sido confirmado y enviado a cocina desde la tablet de mesa, no podrá ser modificado ni cancelado por el cliente. Toda modificación posterior requerirá la validación del personal del restaurante en el Módulo de Administración. |
| **RN-07** | Restricción de acceso administrativo | El acceso a las funciones de edición de la base de datos (gestión de stock, precios, alérgenos y catálogo) requerirá la introducción correcta de un PIN o credenciales de administración. |
| **RN-08** | Acotación de recomendaciones de la IA | El Asistente Nutricional con IA deberá generar sugerencias exclusivamente a partir de los ingredientes y platos disponibles en la base de datos real del restaurante, sin inventar o recomendar alimentos ajenos a la carta. |
| **RN-09** | Composición del precio de boles personalizados | El precio de un bol personalizado se calculará como el precio base del recipiente más el sumatorio del coste de cada ingrediente en función de los gramos seleccionados. |
| **RN-10** | Restablecimiento automático de sesión de mesa (Auto-Reset) | Tras la confirmación y envío de un pedido, la tablet iniciará un temporizador para volver automáticamente al estado inicial de bienvenida ("Modo Cliente"), limpiando la comanda anterior para los siguientes comensales. |

---

## 6.9. Casos límite y situaciones excepcionales

| ID | Situación Excepcional | Causa / Acción del Usuario | Comportamiento y Respuesta del Sistema |
| :--- | :--- | :--- | :--- |
| **CL-01** | Pesaje fuera de rango o texto no numérico | El usuario introduce valores como 0g, números negativos, pesajes superiores a 500g o caracteres alfabéticos al fijar la cantidad de un ingrediente. | La interfaz valida la entrada inmediatamente. Si no es un entero dentro del rango 1,500, bloquea la adición, resalta el campo en rojo y muestra el mensaje: *"Por favor, introduce una cantidad válida entre 1g y 500g"*. |
| **CL-02** | Campos vacíos en el Módulo de Administración | El administrador intenta dar de alta o editar un alimento dejando vacíos campos obligatorios (nombre, precio o macros por 100g). | El controlador de la aplicación intercepta la acción, impide el envío a la base de datos y marca visualmente los campos requeridos no completados. |
| **CL-03** | Registro de alimento duplicado | El administrador intenta registrar un ingrediente o plato fijo cuyo nombre ya existe en el catálogo. | La base de datos y la capa DAO (*Data Access Object*) rechazan la inserción por restricción de clave única. El sistema captura la excepción y notifica al usuario: *"Ya existe un ingrediente registrado con ese nombre"*. |
| **CL-04** | Superación del límite de ingredientes (RN-01) | El cliente intenta añadir un 9.º ingrediente a un bol personalizado. | El sistema bloquea la acción de selección, inhabilita temporalmente los botones de añadir ingredientes y despliega un aviso flotante: *"Has alcanzado el límite máximo de 8 ingredientes por bol"*. |
| **CL-05** | Intento de enviar una comanda vacía | El cliente pulsa el botón "Confirmar y Enviar a Cocina" sin haber añadido ningún plato o bol a la cesta. | El botón de confirmación se mantiene deshabilitado mientras la lista de ítems sea igual a 0, evitando el envío de solicitudes nulas a la base de datos o cocina. |
| **CL-06** | Intento de cancelación o modificación de comanda enviada (RN-06) | El cliente intenta modificar los datos de un pedido cuando la orden ya fue confirmada y enviada a cocina. | La interfaz reinicia o bloquea la edición del pedido enviado. Se muestra una notificación informando que la comanda ya está en preparación y que cualquier cambio requiere la asistencia presencial del personal del restaurante. |
| **CL-07** | Acumulación excesiva de pesaje en un solo ingrediente | El cliente asigna 500g a múltiples ingredientes en un mismo bol, resultando en un volumen total desproporcionado. | El sistema calcula correctamente las calorías acumuladas sin errores numéricos de desbordamiento, pero muestra un aviso informativo de volumen elevado antes de añadir el bol a la comanda. |
| **CL-08** | Exceso global de ingredientes agotados (>10 ingredientes) | Se agotan simultáneamente 11 o más ingredientes del catálogo en el almacén del restaurante. | El sistema aplica la regla de control operativo del CU-02: inhabilita el acceso al creador de boles personalizados y muestra un mensaje informativo indicando la indisponibilidad temporal del servicio por reposición, derivando al cliente hacia los platos fijos. |
| **CL-09** | Agotamiento de ingrediente en tiempo de diseño | El stock de un ingrediente llega a cero mientras el cliente está configurando su bol en la tablet. | El sistema (mediante verificación previa al guardado) detecta la falta de existencias, inhabilita el ingrediente en pantalla con la etiqueta "Agotado" y solicita al usuario sustituirlo antes de confirmar el bol. |
| **CL-10** | Conflicto de pedido simultáneo | Dos tablets envían al mismo tiempo una comanda que consume las últimas unidades disponibles de un ingrediente. | La transacción en la base de datos se ejecuta de forma atómica. La primera comanda descuenta el stock correctamente; la segunda transacción detecta la falta de existencias, revierte la operación (*rollback*), notifica a la segunda tablet e invita a modificar la selección. |
| **CL-11** | Caída de la API externa de IA (RNF-09) | El cliente realiza una consulta en el chatbot pero la API externa (OpenAI/Gemini) no responde, agota el tiempo de espera (*timeout*) o no hay conexión a Internet. | El módulo de IA captura la excepción `IOException` / `TimeoutException` de forma controlada. Muestra un mensaje amigable en el chat: *"El Asistente Nutricional no está disponible en este momento. Puedes consultar nuestra carta o diseñar tu bol normalmente"*, garantizando que el resto de la app siga operativa al 100%. |
| **CL-12** | Interrupción de conexión con la Base de Datos central | La tablet pierde la conexión de red local con el servidor de base de datos durante el envío de un pedido. | El sistema captura la excepción de persistencia, no bloquea ni cierra la aplicación (*crash*), y despliega una pantalla de error reintentable instando al cliente a llamar al personal del restaurante. |
| **CL-13** | Intentos fallidos reiterados de PIN de Administración | Un cliente intenta acceder al panel de administración probando combinaciones arbitrarias de PIN. | El sistema limita el número de intentos consecutivos a 3. Al superar el límite, bloquea temporalmente el formulario de acceso por 60 segundos y registra el evento. |
| **CL-14** | Intento de manipulación del entorno (Salida del Modo Kiosco) | Un usuario intenta salir de la aplicación utilizando gestos del sistema operativo de la tablet o combinaciones de teclas. | La aplicación se ejecuta en pantalla completa (*Kiosk Mode*), bloqueando las barras de navegación del sistema operativo para impedir accesos no autorizados a la configuración del dispositivo. |