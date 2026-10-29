# 6.13. Diseño de la Interfaz

En este apartado se detalla la propuesta gráfica y la experiencia de usuario (UX/UI) diseñada para **EatFit Restaurant**. La interfaz está optimizada para su ejecución en modo kiosco/autoservicio sobre tablets fijas de mesa en formato horizontal (relación de aspecto 16:9 y 16:10), garantizando una navegación táctil, intuitiva y accesible sin necesidad de formación previa ni registro de usuario.

---

## 6.13.1. Mapa del flujo de navegación

El flujo de pantallas se ha concebido para ofrecer una navegación fluida y de mínima profundidad (máximo 2 a 3 toques para completar una orden). El mapa estructurado de navegación entre las 8 vistas del sistema se representa en el siguiente diagrama:

![img.png](../img/mapaFlujoNavegacion.png)

---

## 6.13.2. Descripción detallada de las pantallas principales

### P01. Pantalla de Bienvenida (Modo Kiosco / Standby)
* **Propósito:** Mantener la tablet fija en espera activa de comensales en la mesa.
* **Layout y Componentes:**
    * Imagen de fondo de alta calidad con platos saludables del restaurante.
    * Logotipo destacado de **EatFit Restaurant**.
    * Botón central interactivo pulsante: `"Toca la pantalla para empezar a pedir"`.
    * Aislamiento de sistema operativo (Kiosk Mode, **RNF-06**) para impedir el acceso a la configuración de la tablet.

### P02. Menú Principal de Mesa (Hub de Navegación)
* **Propósito:** Pantalla central de distribución desde la que el cliente selecciona el modo de interacción deseado.
* **Layout y Componentes:**
    * **Panel Izquierdo (Módulos principales):** Tarjetas táctiles grandes con iconografía para acceder a:
        1. *Ver Carta de Platos Fijos* (P03).
        2. *Crear mi Bol Personalizado* (P04).
        3. *Asistente Nutricional con IA* (P05).
    * **Panel Derecho (Métrica Rápida):** Resumen dinámico con el icono del carrito, el número de platos en la comanda actual y el contador total de calorías acumuladas en la mesa.
    * **Área Inferior/Oculta:** Botón discreto de acceso restringido por PIN para el personal (**RN-07**).

### P03. Carta de Platos Fijos
* **Propósito:** Exploración visual del menú predefinido (boles especiales de la casa, ensaladas preparadas).
* **Layout y Componentes:**
    * Rejilla (*grid*) de tarjetas con imagen del plato, nombre, descripción y precio en euros (€).
    * *Badges* informativos destacados con el total de calorías ($\text{kcal}$) y macronutrientes (proteínas, carbohidratos, grasas).
    * Etiquetas de advertencia visual de alérgenos destacados (**RN-05**).
    * Botón táctil primario: `"Añadir a mi mesa"`.
    * Control de disponibilidad: Si un plato contiene un ingrediente fuera de stock, la tarjeta se atenúa mostrando la etiqueta `"No disponible"` (**RN-03**).

### P04. Diseñador de Boles Personalizados (Custom Bowls)
* **Propósito:** Pantalla interactiva en split-screen para configurar platos a medida seleccionando ingredientes y pesaje exacto.
* **Layout en Pantalla Dividida:**
    * **Panel Izquierdo (Selector de Alimentos por Pestañas):**
        * Pestañas fijas de navegación por categoría: *Bases*, *Proteínas*, *Vegetales*, *Toppings*, *Salsas*.
        * Botones de ingredientes con foto, precio/100g y contador flotante de ración.
        * Inhabilitación automática con etiqueta `"Agotado"` para alimentos con stock nulo o insuficiente (**RN-03**).
    * **Panel Central (Control Fijo de Pesaje):**
        * Deslizador (*slider*) táctil y botones $+$ / $-$ para ajustar la cantidad exacta en gramos ($1\text{g} - 500\text{g}$, **RN-02**).
    * **Panel Derecho (Indicador Nutricional en Tiempo Real - RN-04):**
        * Contador circular dinámico con el total acumulado de calorías.
        * 3 Barras de progreso con código de colores para macronutrientes: Proteínas ($\text{g}$), Carbohidratos ($\text{g}$) y Grasas ($\text{g}$).
        * Contador de ingredientes activos: $x / 8$ máximo (**RN-01**). Si se alcanza 8, se bloquea la selección.
        * Módulo de advertencia visual con alérgenos heredados (**RN-05**).
        * Botón primario: `"Añadir Bol al Pedido"`.

### P05. Asistente Nutricional IA (Chatbot)
* **Propósito:** Canal de consulta en lenguaje natural integrado con la API de IA.
* **Layout y Componentes:**
    * Interfaz de mensajería instantánea con historial de conversación.
    * Botones de atajo con consultas predefinidas: *"Alto en proteína (<600 kcal)"*, *"Bajo en carbohidratos"*, *"Apto para celíacos"*.
    * Campo de entrada de texto con teclado táctil en pantalla.
    * Formato de respuesta: Cada recomendación de la IA muestra un bloque visual con la combinación de ingredientes sugerida y un botón directo `"Añadir esta sugerencia a la comanda"`.
    * Manejo de fallos (**RNF-09**): En caso de caída de la API o pérdida de red, la pantalla muestra un aviso informativo de servicio no disponible sin bloquear la app.

### P06. Resumen de Comanda de Mesa (Carrito)
* **Propósito:** Revisión final del pedido antes de su confirmación y envío a la cocina.
* **Layout y Componentes:**
    * Tabla con el listado detallado de ítems seleccionados (con desglose de pesajes e ingredientes de boles custom).
    * Botones para modificar cantidad o eliminar ítems de la cesta.
    * Resumen acumulado total de la mesa: Importe monetario final (€) y desglose consolidado de calorías y macronutrientes.
    * Botón de acción destacado: `"Confirmar y Enviar a Cocina"`.

### P07. Estado del Pedido y Notificación
* **Propósito:** Confirmación visual tras el procesamiento exitoso de la comanda.
* **Layout y Componentes:**
    * Mensaje de éxito visual: *"¡Pedido enviado a cocina! Tu comanda se está preparando."*
    * Indicador de número de pedido y mesa.
    * Contador regresivo visible en pantalla que ejecuta el restablecimiento automático de sesión (**RN-10**, Auto-Reset) para dejar la tablet limpia para los siguientes clientes.

### P08. Panel de Administración (Acceso restringido)
* **Propósito:** Módulo interno para la gestión del inventario y menú por el personal del local.
* **Layout y Componentes:**
    * Formulario de validación de PIN de seguridad (**RN-07**, **CL-13**).
    * Tabla interactiva CRUD para actualizar existencias de almacén en gramos (`stock_disponible_g`), modificar precios por 100g y activar/desactivar ingredientes o platos fijos.

---

## 6.13.3. Propuesta inicial de interfaz gráfica (Prototipado)

Los bocetos, wireframes interactivos y prototipos de alta fidelidad han sido desarrollados en la plataforma **Figma**, respetando los estándares de diseño para pantallas táctiles de restaurante en modo horizontal.

* **Enlace al proyecto de diseño en Figma:**  
  [Ver Diseño en Figma](https://www.figma.com/design/QgOTataEl9MFIfEvNT22b0/Sin-t%C3%ADtulo?node-id=0-1&t=DseP6uVXbbYVKHS7-1)

* **Enlace a la vista previa interactiva (Prototipo ejecutable):**  
  [Ver Prototipo Interactivo en Figma](https://www.figma.com/proto/QgOTataEl9MFIfEvNT22b0/Sin-t%C3%ADtulo?node-id=0-1&t=DseP6uVXbbYVKHS7-1)
  [Ver Prototipo Interactivo en Figma](https://www.figma.com/proto/QgOTataEl9MFIfEvNT22b0/Sin-t%C3%ADtulo?node-id=0-1&t=DseP6uVXbbYVKHS7-1)