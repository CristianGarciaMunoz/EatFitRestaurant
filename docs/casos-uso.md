# EatFit Restaurant - Actores y Casos de Uso

## 6.7. Actores y casos de uso

### 6.7.1. Identificación de actores

| Actor | Tipo | Descripción |
| :--- | :--- | :--- |
| **Cliente (Mesa)** | Humano / Principal | Cliente del establecimiento que interactúa con la tablet fija de la mesa en "Modo Cliente". No requiere registro previo. Su objetivo es consultar la carta, diseñar boles personalizados, recibir asesoramiento nutricional y enviar comandas. |
| **Administrador / Personal** | Humano / Principal | Empleado o gestor del restaurante que se autentica mediante PIN o credenciales seguras para acceder al "Modo Administración". Encargado del mantenimiento de la base de datos (ingredientes, platos fijos, alérgenos y stock). |
| **Sistema de IA (API externa)** | Sistema / Secundario | Servicio de Inteligencia Artificial (API OpenAI / Gemini) que procesa las consultas formuladas en lenguaje natural y devuelve sugerencias nutricionales basadas en los datos reales del catálogo. |

### 6.7.2. Tabla de casos de usos principales

| ID | Casos de uso | Actor | Descripción |
| :--- | :--- | :--- | :--- |
| **CU-01** | Consultar carta de platos fijos | Cliente | Permite explorar los platos predefinidos del restaurante con su desglose completo de calorías, macronutrientes y alérgenos. |
| **CU-02** | Diseñar bol personalizado | Cliente | Permite seleccionar de 1 a 8 ingredientes del catálogo y definir su pesaje exacto en gramos. |
| **CU-03** | Consultar recálculo nutricional en tiempo real | Cliente | Muestra dinámicamente el total acumulado de calorías, macronutrientes y advertencias de alérgenos según los ingredientes seleccionados. |
| **CU-04** | Consultar al Asistente Nutricional IA | Cliente / Sistema de IA | Permite realizar preguntas en lenguaje natural y recibir recomendaciones de platos o combinaciones según metas calóricas o proteicas. |
| **CU-05** | Confirmar y enviar comanda de mesa | Cliente | Muestra el resumen del pedido (ítems, precio y macros totales) y procesa el envío de la comanda a cocina. |
| **CU-06** | Autenticar Administrador | Administrador | Valida las credenciales o PIN del personal para habilitar el acceso a la gestión privada del sistema. |
| **CU-07** | Gestionar catálogo de ingredientes (CRUD) | Administrador | Permite dar de alta, modificar, consultar y eliminar ingredientes, así como definir sus macros por 100g y sus alérgenos. |
| **CU-08** | Gestionar platos fijos de la carta | Administrador | Permite añadir, editar o retirar platos predefinidos del menú del restaurante. |
| **CU-09** | Actualizar stock de inventario | Administrador | Permite ajustar la cantidad disponible de cada alimento en almacén, afectando a la disponibilidad de selección en las tablets. |

---

## 6.8. Especificación de casos de uso

### CU-02: Diseñar bol personalizado

* **Actor o actores:** Cliente
* **Objetivo:** Permitir al cliente configurar un plato a medida seleccionando hasta 8 ingredientes del catálogo y especificando el pesaje en gramos para cada uno.
* **Precondiciones:**
    1. La tablet debe estar activa en "Modo Cliente".
    2. El catálogo no debe superar el límite máximo tolerado de 10 ingredientes fuera de stock simultáneamente.
* **Flujo principal:**
    1. El cliente selecciona la opción "Crear mi Bol Personalizado" en la pantalla táctil de la tablet.
    2. El sistema verifica que el número total de ingredientes deshabilitados por falta de stock en la base de datos es menor o igual a 10.
    3. El sistema despliega el catálogo de ingredientes clasificados por categorías (bases, proteínas, vegetales, toppings, salsas), marcando visualmente como "Agotado" los ingredientes sin existencias.
    4. El cliente selecciona un ingrediente disponible.
    5. El sistema solicita al cliente especificar la cantidad en gramos deseada para dicho ingrediente.
    6. El cliente fija el pesaje y confirma la adición.
    7. El sistema comprueba que el ingrediente seleccionado cuenta con stock suficiente y que no se ha superado el límite de 8 ingredientes por bol (RN-01).
    8. El sistema añade el ingrediente a la lista del bol y actualiza en pantalla el desglose nutricional acumulado en tiempo real (CU-03).
    9. El cliente repite los pasos 4 a 8 para cada ingrediente deseado.
    10. El cliente pulsa el botón "Añadir Bol al Pedido".
    11. El sistema guarda la configuración del bol en la comanda actual de la mesa.
* **Flujos alternativos:**
    * **FA-01 (Modificar pesaje o eliminar ingrediente):** En el paso 8, el cliente selecciona un ingrediente ya añadido al bol para cambiar sus gramos o eliminarlo. El sistema actualiza inmediatamente la lista y recalcula los totales de calorías, macronutrientes y alérgenos.
    * **FA-02 (Cancelar diseño del bol):** En cualquier momento antes del paso 10, el cliente pulsa "Cancelar". El sistema descarta la configuración actual y regresa al menú principal sin modificar la comanda.
* **Excepciones:**
    * **E-01 (Exceso de ingredientes fuera de stock - Más de 10 agotados):** Si en el paso 2 el sistema detecta que hay más de 10 ingredientes agotados simultáneamente, bloquea el acceso al creador de boles y muestra el mensaje: *"El servicio de boles personalizados está temporalmente no disponible por reposición de ingredientes. Por favor, consulte nuestra selección de platos fijos."*
    * **E-02 (Límite de ingredientes en bol alcanzado - RN-01):** Si en el paso 7 el cliente intenta añadir un noveno ingrediente al bol, el sistema muestra una alerta visual informando que se ha alcanzado el límite máximo de 8 ingredientes y bloquea la selección.
    * **E-03 (Rango de pesaje no válido - RN-02):** Si en el paso 6 el cliente introduce un pesaje igual o menor a 0g o mayor a 500g, el sistema muestra una advertencia y exige un valor dentro del rango permitido (1g-500g).
    * **E-04 (Stock agotado durante la selección - RN-03):** Si un ingrediente se queda sin stock mientras el cliente interactúa con el creador, el sistema inhabilita su casilla en tiempo real y muestra la etiqueta "Agotado".
* **Postcondiciones:** El bol personalizado queda registrado temporalmente en la comanda activa de la mesa con sus métricas nutricionales y precio calculados.

---

### CU-04: Consultar al Asistente Nutricional con IA

* **Actor o actores:** Cliente / Sistema de IA
* **Objetivo:** Ofrecer recomendaciones de platos o ingredientes personalizadas en lenguaje natural según las metas nutricionales expresadas por el cliente.
* **Precondiciones:**
    1. La tablet debe estar activa en el "Modo Cliente".
    2. El catálogo de alimentos y platos debe estar cargado en la base de datos del restaurante.
* **Flujo principal:**
    1. El cliente accede a la sección "Asistente Nutricional IA" en la interfaz.
    2. El cliente escribe una consulta o selecciona un atajo predefinido (ej. *"Sugiéreme una opción alta en proteína de menos de 600 kcal"*).
    3. El cliente pulsa "Enviar".
    4. El sistema en Java recopila el catálogo de alimentos y platos disponibles en la base de datos local (contexto).
    5. El sistema envía la consulta del usuario y el contexto formateado a la API externa de Inteligencia Artificial (OpenAI / Gemini).
    6. La API externa procesa la solicitud y devuelve la recomendación en lenguaje natural basada exclusivamente en los datos del restaurante (RN-08).
    7. El sistema muestra la respuesta de la IA en la pantalla del chat.
    8. El cliente visualiza la propuesta y, opcionalmente, selecciona uno de los platos sugeridos para añadirlo directamente a su pedido.
* **Flujos alternativos:**
    * **FA-01 (Selección directa de sugerencia):** En el paso 8, el cliente pulsa el botón "Añadir a mi comanda" asociado a uno de los platos o boles sugeridos por la IA. El sistema incorpora el ítem a la comanda activa.
* **Excepciones:**
    * **E-01 (Fallo de conexión con la API de IA - RNF-09):** Si en el paso 5 la API externa no responde o no hay conexión a Internet, el sistema captura la excepción de forma controlada y muestra un mensaje amigable: *"El Asistente Nutricional no está disponible en este momento. Puedes consultar nuestra carta fija o crear tu bol personalizado con recálculo dinámico"*.
    * **E-02 (Consulta no relacionada o inapropiada):** Si el cliente realiza una pregunta ajena al ámbito de la carta o del restaurante, la IA responde cordialmente reorientando al usuario hacia el menú disponible.
* **Postcondiciones:** El historial de conversación del chat permanece activo durante la sesión actual de la mesa.

---

### CU-05: Confirmar y enviar comanda de mesa

* **Actor o actores:** Cliente
* **Objetivo:** Revisar el resumen completo de la comanda (ítems, coste final, desglose nutricional acumulado) y enviar el pedido a la cocina del restaurante.
* **Precondiciones:** Debe existir al menos un plato (fijo o personalizado) incorporado en la comanda de la mesa.
* **Flujo principal:**
    1. El cliente pulsa sobre el icono "Ver mi Comanda" o "Tramitar Pedido".
    2. El sistema muestra la lista detallada de platos seleccionados, el coste total en euros (€) y el resumen acumulado de calorías, proteínas, carbohidratos, grasas y presencia de alérgenos.
    3. El cliente revisa la comanda y pulsa el botón "Confirmar y Enviar a Cocina".
    4. El sistema muestra una ventana emergente de confirmación final.
    5. El cliente ratifica el pedido pulsando "Sí, enviar".
    6. El sistema descuenta del inventario las cantidades correspondientes de cada ingrediente consumido.
    7. El sistema registra el pedido en el sistema central de cocina con estado "PENDIENTE".
    8. El sistema muestra en pantalla un mensaje de éxito ("¡Pedido enviado a cocina!") e inicia la cuenta atrás de auto-reset (RN-10).
* **Flujos alternativos:**
    * **FA-01 (Modificar comanda antes de confirmar):** En el paso 2, el cliente elimina un plato o pulsa "Añadir más productos". El sistema vuelve a la pantalla de la carta manteniendo los ítems no eliminados.
    * **FA-02 (Cancelar en ventana de confirmación):** En el paso 5, el cliente pulsa "Volver". El sistema cierra la ventana emergente y regresa al resumen del pedido en el paso 2.
* **Excepciones:**
    * **E-01 (Rotura de stock de última hora):** Si en el paso 6 el sistema detecta que un ingrediente ha quedado sin stock justo antes del envío (ej. por un pedido simultáneo en otra tablet), informa al cliente del ítem afectado, cancela el descuento de stock y permite sustituir el ingrediente.
    * **E-02 (Error de persistencia en BD):** Si falla la conexión con la base de datos central al registrar el pedido, el sistema notifica al usuario en pantalla y solicita la asistencia del personal del restaurante.
* **Postcondiciones:**
    * El pedido queda grabado de forma inmutable en la base de datos (RN-06).
    * El stock del inventario se actualiza automáticamente.
    * La tablet programa el restablecimiento de sesión ("Modo Cliente" limpio) tras el temporizador (RN-10).

---

### CU-06: Autenticar Administrador

* **Actor o actores:** Administrador / Personal
* **Objetivo:** Validar las credenciales o PIN de seguridad para permitir al personal acceder al panel privado de gestión del restaurante.
* **Precondiciones:** La aplicación se encuentra en ejecución en cualquier tablet o terminal.
* **Flujo principal:**
    1. El empleado accede al menú oculto o botón de acceso restringido "Administración".
    2. El sistema solicita la introducción del PIN o contraseña de administrador.
    3. El empleado introduce sus credenciales y pulsa "Acceder".
    4. El sistema valida el hash de las credenciales contra la base de datos (RNF-05).
    5. El sistema habilita la sesión de administración y redirige al empleado al "Panel de Control de Gestión".
* **Flujos alternativos:**
    * **FA-01 (Cancelar inicio de sesión):** En el paso 2, el empleado decide no autenticarse y pulsa "Volver". El sistema regresa al "Modo Cliente".
* **Excepciones:**
    * **E-01 (Credenciales/PIN incorrecto):** Si en el paso 4 las credenciales no coinciden, el sistema muestra el error "PIN o credenciales incorrectas", incrementa el contador de intentos fallidos y no concede el acceso.
* **Postcondiciones:** El sistema concede permisos para acceder a los módulos de gestión (CRUD de ingredientes, platos fijos y stock).

---

### CU-07: Gestionar catálogo de ingredientes (CRUD)

* **Actor o actores:** Administrador / Personal
* **Objetivo:** Permitir dar de alta, consultar, actualizar o dar de baja ingredientes en la base de datos del restaurante, definiendo sus precios, valores nutricionales por cada 100g y alérgenos.
* **Precondiciones:** El Administrador debe haberse autenticado correctamente (CU-06).
* **Flujo principal:**
    1. El Administrador selecciona "Gestión de Ingredientes" en el Panel de Control.
    2. El sistema lista todos los ingredientes registrados indicando nombre, categoría, macros por 100g, precio y alérgenos asociados.
    3. El Administrador elige realizar una de las operaciones CRUD:
        * **Alta:** Introduce nombre, categoría, calorías, proteínas, carbohidratos, grasas, precio/100g y marca los alérgenos presentes.
        * **Modificación:** Selecciona un ingrediente existente y edita cualquiera de sus atributos.
        * **Baja:** Selecciona un ingrediente y confirma su eliminación o desactivación del catálogo.
    4. El Administrador guarda los cambios.
    5. El sistema valida la integridad de los datos (valores numéricos mayores a cero, campos obligatorios no vacíos).
    6. El sistema impacta los cambios en la base de datos y muestra un mensaje de confirmación.
* **Flujos alternativos:**
    * **FA-01 (Desactivar ingrediente en lugar de eliminar):** En la operación de baja, si el ingrediente forma parte del historial de pedidos antiguos, el sistema realiza un "borrado lógico" (cambia su estado a inactivo) para no romper la integridad referencial.
* **Excepciones:**
    * **E-01 (Nombre de ingrediente duplicado):** Si el Administrador intenta dar de alta un ingrediente con un nombre que ya existe en la base de datos, el sistema bloquea el registro y solicita un nombre único.
    * **E-02 (Valores nutricionales incoherentes):** Si se introducen valores nutricionales o precios negativos, el sistema muestra un mensaje de validación y bloquea el guardado.
* **Postcondiciones:** El catálogo de ingredientes queda actualizado en la base de datos, afectando de forma inmediata a la disponibilidad y recálculo en las tablets del restaurante.