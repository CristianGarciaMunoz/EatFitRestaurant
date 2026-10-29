# EatFit Restaurant - Documentación del Proyecto

## 1. Identificación del proyecto

* **Nombre:** EatFit Restaurant.
* **Autor:** Cristian García Muñoz
* **Descripción breve de la aplicación:** EatFit Restaurant es una app de comida saludable donde el cliente puede elegir platos de la carta o armar su propio bol personalizado calculando calorías y nutrientes exactos en tiempo real según los gramos elegidos. Todo gestionado con arquitectura Java MVC, control de alérgenos/stock y un chatbot de IA que asesora al usuario.
* **Versión y fecha del documento:** Versión 1.0 / 05/10/2026

---

## 2. Descripción general

### 2.1. Descripción de la aplicación
EatFit Restaurant es una aplicación de gestión gastronómica y comercialización orientada al sector de la restauración saludable (*fitness / wellness*). La plataforma permite a los clientes consultar la carta digital de platos fijos, así como diseñar sus propios boles totalmente personalizados, eligiendo alimentos específicos y ajustando su cantidad en gramos.

A través de un motor de cálculo nutricional integrado en el backend, la aplicación calcula dinámicamente las calorías y los macronutrientes (proteínas, carbohidratos y grasas) en tiempo real según el pesaje seleccionado. Además, la aplicación incluye un sistema de control de stock y advertencia de alérgenos, así como un Asistente Nutricional con IA que guía y asesora al usuario en función de sus objetivos físicos o restricciones dietéticas.

### 2.2. Problema o necesidad
En los establecimientos de restauración tradicional y comida rápida, las personas que siguen planes nutricionales estructurados (deportistas, personas en etapa de volumen/definición o usuarios con restricciones alimentarias) enfrentan dificultades para adaptar el menú a sus necesidades nutricionales reales:

* **Falta de información nutricional exacta:** Las cartas habituales no muestran el desglose detallado de macronutrientes al modificar o personalizar ingredientes.
* **Inflexibilidad en las raciones:** La imposibilidad de ajustar el pesaje exacto de las fuentes de proteína o carbohidratos dificulta el cumplimiento de dietas por objetivos calóricos.
* **Ausencia de asesoramiento personalizado e inmediato:** Los clientes suelen desconocer qué combinación de alimentos se ajusta mejor a sus macros diarios sin consultar a personal especializado.

EatFit Restaurant resuelve esta necesidad ofreciendo flexibilidad total en la configuración del plato con cálculo automático transparente y asistencia inteligente en tiempo real.

### 2.3. Objetivos

#### 2.3.1. Objetivo general
Proporcionar una plataforma digital para la restauración saludable que facilite a los clientes la configuración de menús personalizados con transparencia nutricional total en tiempo real, al tiempo que optimiza la gestión operativa, el control de inventario y la atención al cliente del restaurante.

#### 2.3.2. Objetivos específicos
* **Garantizar la transparencia nutricional:** Permitir la creación de platos a medida con el cálculo preciso y automático de calorías y macronutrientes (proteínas, carbohidratos y grasas) en función del pesaje exacto de cada ingrediente.
* **Reforzar la seguridad alimentaria:** Identificar de forma clara y automatizada los alérgenos presentes en cada ingrediente y plato para proteger la salud de los consumidores.
* **Aumentar la eficiencia en el control de inventario:** Automatizar la gestión de stock para inhabilitar al instante los ingredientes agotados, evitando errores en la toma de pedidos.
* **Ofrecer atención personalizada e inmediata:** Guiar al cliente mediante un asistente virtual capaz de recomendar combinaciones de alimentos alineadas con sus metas físicas (ganancia muscular, pérdida de grasa) o necesidades dietéticas.
* **Agilizar la gestión del establecimiento:** Dotar al personal del restaurante de un módulo centralizado para administrar el catálogo de alimentos, precios, platos fijos y disponibilidad de stock de forma sencilla.

### 2.4. Usuario objetivo
* **Cliente / Usuario Final:** Persona interesada en la alimentación saludable o nutrición deportiva. Puede explorar la carta, configurar boles personalizados seleccionando ingredientes y pesajes, consultar información de alérgenos y solicitar recomendaciones al Asistente Nutricional IA.
* **Administrador / Personal del Restaurante:** Usuario encargado del mantenimiento de la plataforma. Gestiona el catálogo de alimentos (datos nutricionales por 100g, alérgenos), actualiza el stock disponible y gestiona el menú de platos fijos.

---

## 3. Alcance del proyecto

### 3.1. Dentro del alcance
Las siguientes funcionalidades forman parte del núcleo operativo de la aplicación y se desarrollarán por completo durante el proyecto:

* **Gestión del Catálogo de Alimentos e Ingredientes:** Mantenimiento (CRUD) de ingredientes con registro de sus macronutrientes (proteínas, carbohidratos, grasas) y calorías referenciados por cada 100g. Asignación de etiquetas de alérgenos y control de disponibilidad de stock por ingrediente.
* **Gestión de Platos Fijos de la Carta:** Consulta e interacción con la carta predefinida del restaurante (boles especiales, ensaladas de la casa). Desglose nutricional completo y visibilidad de alérgenos de cada plato fijo.
* **Diseñador de Platos Personalizados (Custom Bowls):** Configuración de boles a medida mediante la selección de alimentos base, proteínas, vegetales y salsas. Elección del pesaje exacto en gramos ($g$) por cada ingrediente seleccionado. Aplicación de la regla de negocio RN-01 (límite máximo de 8 ingredientes por bol personalizado).
* **Motor de Cálculo Nutricional Dinámico (Java):** Recálculo en tiempo real del total de calorías y macronutrientes a medida que el usuario añade, modifica o ajusta los gramos de los ingredientes de su bol.
* **Control de Stock y Alérgenos en Interfaz:** Deshabilitación automática de ingredientes en el diseñador cuando su stock sea nulo o insuficiente. Advertencias visuales de alérgenos según la selección del cliente.
* **Asistente Nutricional con IA (Chatbot):** Módulo integrado en Java conectado a la API de Inteligencia Artificial (OpenAI / Gemini). Capacidad de leer la carta/alimentos de la base de datos y ofrecer recomendaciones personalizadas basadas en objetivos (ej. *"Sugiéreme un bol de 500 kcal con más de 40g de proteína"*).
* **Módulo de Administración:** Panel de control restringido para el personal del restaurante orientado a la gestión de inventario, actualización de alimentos y mantenimiento del menú.
* **Persistencia de Datos y Arquitectura MVC:** Base de datos relacional para el almacenamiento persistente de ingredientes, platos, stock y datos del menú. Arquitectura Java desacoplada bajo el patrón Modelo-Vista-Controlador (MVC).

### 3.2. Fuera del alcance
Las siguientes funcionalidades no se implementarán en la versión v1.0 para no sobrecargar el tiempo de desarrollo, pudiendo abordarse en versiones futuras del software:

* **Pasarela de Pago Real en Línea:** No se integrarán APIs de pago real (Stripe, PayPal, TPV Virtual). La tramitación del pedido/comanda se simulará internamente en el sistema.
* **Sistema de Geolocalización y Tracking de Repartidores:** No se incluirá mapas interactivos (Google Maps API) ni seguimiento GPS en tiempo real de repartidores.
* **Sincronización con Wearables o Apps de Salud:** Se excluye la integración con plataformas externas como Apple Health, Google Fit o MyFitnessPal.
* **Gestión Multi-Restaurante / Franquicias:** La v1.0 se diseñará exclusivamente para la gestión de un único establecimiento o local.
* **Reservas de Mesas Físicas:** No se incluirá módulo para la gestión o reserva de espacios físicos dentro del restaurante.
* **Notificaciones Push o Envío de SMS:** La comunicación con el usuario se limitará a la propia interfaz de la aplicación, omitiendo pasarelas externas de mensajería (Twilio, Firebase Cloud Messaging).

---

## 11. Arquitectura de la aplicación

En este apartado se define la estructura técnica del software para EatFit Restaurant, fundamentada en una arquitectura por capas desacoplada que aplica el patrón de diseño Modelo-Vista-Controlador (MVC) en Java. Esta organización garantiza una separación estricta de responsabilidades entre la representación visual en la tablet, la lógica del restaurante y el acceso a la base de datos.

### 11.1. Justificación de la arquitectura elegida
Se ha optado por una arquitectura por capas basada en MVC por los siguientes motivos clave:

* **Separación de responsabilidades:** Modificar la interfaz gráfica (por ejemplo, pasar de JavaFX/Swing a un frontend web o React Native) no altera la lógica de cálculo nutricional en Java ni las consultas SQL a la base de datos.
* **Mantenibilidad y Limpieza de Código:** Toda la lógica de negocio (fórmulas de cálculo de calorías/macros, validación de límite de 8 ingredientes RN-01, control de stock RN-03) queda concentrada en servicios Java especializados, evitando código duplicado en las vistas.
* **Testeabilidad:** Permite realizar pruebas unitarias con JUnit sobre las reglas de negocio y los cálculos nutricionales del backend de forma independiente a la interfaz gráfica.
* **Resiliencia ante fallos externos:** La integración de la API externa de Inteligencia Artificial (OpenAI / Gemini) se aísla en un servicio específico, asegurando que si la conexión a la IA falla, el resto de la aplicación continúe operando con total normalidad.

### 11.2. Componentes del sistema y responsabilidades
El sistema se compone de 4 capas principales más el servicio externo de Inteligencia Artificial:

| Capa / Módulo | Componente | Responsabilidad Principal |
| :--- | :--- | :--- |
| **1. Interfaz Gráfica (Vista)** | Vista Cliente (Tablet) | Presenta la carta digital, el diseñador de boles interactivo y el chat del Asistente Nutricional optimizado para pantallas táctiles en mesa. |
| | Vista Administración | Proporciona el panel privado para que el personal edite el catálogo de ingredientes, actualice stock y gestione platos fijos. |
| **2. Lógica de Negocio (Controladores y Servicios)** | Controladores (Controller) | Reciben los eventos e interacciones de la Vista, coordinan el flujo de datos y devuelven las respuestas procesadas a la pantalla. |
| | Motor de Cálculo Nutricional | Aplica las fórmulas proporcionales dinámicas para calcular calorías, proteínas, carbohidratos y grasas en tiempo real según el pesaje ($g$). |
| | Servicios de Negocio (Service) | Validan las reglas de negocio (RN-01 a RN-10), gestionan la lógica de comandas y filtran alérgenos. |
| | Integrador de API de IA | Formatea el contexto de la base de datos y gestiona las peticiones HTTP/JSON hacia la API externa de Inteligencia Artificial. |
| **3. Acceso a Datos** | Repositorios / DAO (*Data Access Object*) | Encapsulan todas las sentencias SQL (CRUD) aislando la lógica de la base de datos del resto de la aplicación mediante objetos Java (DTO). |
| **4. Base de Datos** | BD Relacional (MySQL / PostgreSQL / SQLite) | Almacena de forma persistente e inmutable los ingredientes, recetas, platos fijos, alérgenos, comandas y credenciales. |
| **Servicio Externo** | API de IA (OpenAI / Gemini) | Servicio en la nube consumido por el backend Java para procesar las consultas nutricionales del cliente en lenguaje natural. |

### 11.3. Mecanismos de comunicación entre capas
La comunicación entre los componentes sigue una jerarquía unidireccional y ordenada:

1. **Flujo de Usuario (Vista → Controlador):** El cliente selecciona un ingrediente y ajusta sus gramos en la tablet. La Vista invoca al método correspondiente del Controlador pasando los datos.
2. **Flujo de Negocio (Controlador → Servicio):** El Controlador solicita al `ServicioNutricional` el recálculo de macros y la verificación de reglas de negocio.
3. **Flujo de Persistencia (Servicio → DAO → Base de Datos):** Si se requiere consultar o modificar información (ej. verificar stock), el Servicio invoca al `IngredienteDAO`, el cual ejecuta la consulta SQL y mapea las filas devueltas a objetos Java.
4. **Flujo de Respuesta (Base de Datos → DAO → Servicio → Controlador → Vista):** Los datos procesados retornan por la cadena y el Controlador ordena a la Vista actualizar la pantalla táctil en menos de 200ms.
5. **Flujo del Chatbot de IA:** Cuando el usuario envía una pregunta en el chat, el Controlador invoca al `ServicioIA`. Este recopila los datos del menú desde el DAO, envía una petición asíncrona a la API externa de IA y devuelve la respuesta formateada a la Vista.

### 11.4. Diagrama de arquitectura del sistema

![img.png](img/diagramaArquitectura.png)

---

## 14. Tecnologías propuestas

| Elemento | Tecnología prevista | Justificación |
| :--- | :--- | :--- |
| **Lenguaje** | Java | Lenguaje principal obligatorio del curso. Proporciona un tipado estricto, robustez en la orientación a objetos y un rendimiento óptimo para el motor de cálculo nutricional dinámico. |
| **Control de versiones** | Git + GitHub | Estándar de la industria exigido para el versionado del código, la gestión de ramas y el almacenamiento del repositorio privado con su estructura de carpetas y commits evolutivos. |
| **Entorno** | Visual Studio Code / IntelliJ IDEA | Entornos de desarrollo integrados (IDE) seleccionados por su excelente soporte para Java, extensiones de diagramas Mermaid, control de Git integrado y herramientas de depuración. |
| **Base de datos** | MySQL | Sistema de gestión de bases de datos relacional (RDBMS) que garantiza la integridad referencial de los catálogos de alimentos, alérgenos y transacciones de stock mediante el patrón DAO. |
| **Framework** | Arquitectura MVC | Desarrollo bajo el patrón Modelo-Vista-Controlador estructurado en Java puro, evitando la sobreingeniería y facilitando la comprensión y el mantenimiento de las capas de negocio y persistencia. |
| **Interfaz** | JavaFX / Swing o Interfaz Web | Opciones flexibles para implementar la interfaz gráfica de usuario en modo kiosco/tablet, separando estrictamente la Vista del Controlador y el Modelo de datos. |
| **Otras tecnologías** | API OpenAI / Gemini (SDK Java) + Figma | Consumo externo de la API de Inteligencia Artificial para el Asistente Nutricional inteligente y herramientas de prototipado rápido para diseñar las pantallas de la tablet de mesa sin código previo. |

---

## 15. Registro del uso de IA

| ID | Tarea | Herramienta | Objetivo | Resultado | Decisión tomada |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **IA-01** | Requisitos | Gemini | Detectar requisitos posibles para una aplicación de restauración fitness. | Se obtuvo una lista genérica que incluía el registro e inicio de sesión obligatorio de usuarios. | Ajuste aplicado: Se rechazó el sistema de cuentas de usuario debido a que la aplicación operará mediante tablets fijas de autoservicio en las mesas del restaurante. Se rediseñó el requisito hacia un acceso exclusivo mediante PIN para el Administrador. |
| **IA-02** | Casos límite | Gemini | Buscar errores de diseño y situaciones excepcionales. | Propuesta de casos límite centrados en pasarelas de pago y errores de GPS. | Ajuste aplicado: Se descartaron por estar fuera del alcance v1.0. Se reorientaron los casos límite hacia el control de stock en tiempo real, el rebase del límite de 8 ingredientes (RN-01) y la gestión de la pérdida de conexión con la API de IA (RNF-09). |
| **IA-03** | Modelo de datos | Gemini | Revisar las relaciones y el esquema relacional de las tablas. | Propuesta inicial de diagrama E-R con una relación ternaria confusa entre Administrador, Cliente e Ingredientes. | Ajuste aplicado: Se rechazó la relación ternaria por carecer de sentido en el dominio. Se estructuró un modelo relacional limpio basado exclusivamente en asociaciones binarias y tablas intermedias (`bol_ingredientes`, `plato_fijo_ingredientes`). |
| **IA-04** | Arquitectura del Sistema | Gemini | Sintetizar la arquitectura por capas en un diagrama Mermaid. | La IA generó un enlace bidireccional inválido (`<-->`) con etiquetas de texto, provocando un error de sintaxis en el compilador. | Ajuste aplicado: Se corrigió manualmente el operador a `---` para asegurar que el diagrama renderizara correctamente en VS Code y GitHub. |
| **IA-05** | Diseño Inicial de Clases | Gemini | Definir las clases principales orientadas a objetos bajo el patrón MVC. | Propuesta de almacenar los ingredientes de un bol personalizado dentro de un mapa de objetos (`Map<Ingrediente, Integer>`). | Ajuste aplicado: Se introdujo una entidad explícita intermedia (`LineaBol`) para modelar correctamente los atributos de la relación en Java y facilitar la persistencia DAO. |
| **IA-06** | Interfaz de Usuario (UI/UX) | Gemini + Figma | Definir el flujo de pantallas y wireframes para la aplicación. | Sugerencia inicial de diseño vertical optimizado para smartphones con cuentas de usuario. | Ajuste aplicado: Se modificó radicalmente hacia una interfaz horizontal de tablet (16:9) en modo kiosco sin registro previo, estructurada en pantalla dividida (estilo Sushisom a la izquierda y resumen de macros a la derecha). |

---

## 16. Evaluación crítica

### 16.1. ¿En qué tareas te ha resultado útil la IA?
La IA me ha resultado útil para:
* Estructurar la documentación técnica asegurando que cumpla con la plantilla.
* Definir la base de datos.
* Generar diagramas desde Mermaid.
* Anticipar casos límite y excepciones técnicas.
* Crear un prototipo que concuerde con la idea.
* Completar los requisitos.
* Identificar todos los casos de uso.
* Dar coherencia a las reglas de negocio.
* Organizar correctamente un modelo de datos.

### 16.2. ¿Qué propuestas de la IA has rechazado?
* **Sistemas de autenticación y perfiles de cliente:** La IA sugirió inicialmente un modelo de cuentas de usuario y registro obligatorio; fue rechazado porque la aplicación opera mediante tablets fijas de autoservicio en las mesas del local, donde el cliente interactúa de forma directa y anónima.
* **Pasarelas de pago online y geolocalización:** Se desecharon por estar fuera del alcance de la versión v1.0, priorizando un sistema de comandas enfocado en el envío interno a cocina y control por PIN para el personal.
* **Relaciones ternarias complejas en el modelo de datos:** Se rechazaron por dificultar el mapeo en la capa de persistencia DAO con Java, simplificándolas a asociaciones binarias limpias y tablas intermedias.

### 16.3. ¿Has detectado algún error o propuesta inadecuada?
* **En el diagrama Entidad-Relación inicial:** La IA asoció erróneamente al administrador de forma directa con los boles personalizados de los clientes, lo cual carecía de lógica en el dominio del negocio.
* **En los diagramas de arquitectura en Mermaid:** La IA generó sintaxis con enlaces bidireccionales inválidos acompañados de etiquetas, provocando errores de análisis en el compilador gráfico, los cuales tuvieron que corregirse manualmente.
* **Uso de Mapas genéricos (`Map<Ingrediente, Integer>`):** La IA sugirió inicialmente guardar la composición de un bol dentro de un mapa de Java. Se rechazó esta idea y se optó por crear la clase `LineaBol`, lo que permite encapsular el pesaje en gramos ($g$) y los métodos de cálculo proporcional por ingrediente, manteniendo un mapeo limpio con la tabla intermedia `bol_ingredientes` de la base de datos.

### 16.4. ¿Qué decisiones has tomado tú directamente?
Todas las decisiones estratégicas y de arquitectura las he tomado yo, como autor del proyecto:
* La selección del dominio (EatFit Restaurant) y la acotación de la complejidad técnica para garantizar la viabilidad del desarrollo en el plazo previsto.
* La definición de la Regla de Negocio RN-01 (establecer un límite máximo de 8 ingredientes por bol personalizado) para simplificar tanto la experiencia táctil en la tablet como el motor de cálculo de macronutrientes en Java, y también ser realistas con la posible falta de ingredientes en casos excepcionales.
* La elección del paradigma de interacción mediante tablets fijas de mesa en modo kiosco y la protección del módulo de administración mediante un PIN de empleado.

### 16.5. ¿Ha cambiado el diseño inicial de tu proyecto como consecuencia de utilizar IA?
El propósito fundamental de la aplicación no ha cambiado, pero el diseño se ha optimizado y se ha hecho más robusto. Gracias a la iteración con la IA, se incorporaron controles defensivos más sólidos ante roturas de stock, y se estructuró un modelo relacional limpio bajo una arquitectura limpia en capas MVC.