# EatFit Restaurant 🥗🏋️‍♂️

> Aplicación de gestión gastronómica y comercialización orientada al sector de la restauración saludable (*fitness / wellness*). Permite a los comensales consultar platos fijos de la carta o diseñar boles personalizados con recálculo dinámico de macronutrientes en tiempo real, gestión de stock, alérgenos, integración con Inteligencia Artificial (Google Gemini) y panel de administración protegido.

* **Autor:** Cristian García Muñoz
* **Módulo:** Desarrollo Asistido por Inteligencia Artificial (DAIA) - 2º DAM
* **Arquitectura:** MVC por capas desacopladas (`model`, `dao`, `service`, `controller`, `view`, `util`)
* **Versión:** 1.1 (aplicación completa + pruebas, calidad y auditoría de seguridad)

---

## 🛠️ Tecnologías y Decisiones de Diseño

* **Lenguaje:** Java 17 LTS.
* **Gestor de dependencias:** Apache Maven.
* **Base de datos:** MySQL 8.x con persistencia mediante **JDBC puro** (`DriverManager`, `PreparedStatement` y transacciones manuales, sin ORMs).
* **Seguridad:** Cifrado de credenciales administrativas mediante `jBCrypt` (`RNF-05`).
* **Inteligencia Artificial:** Google Gemini REST API (`gemini-2.5-flash`) consumida de forma asíncrona mediante `java.net.http.HttpClient` y `Gson`, con modo degradado tolerante a fallos (`RNF-09`).
* **Interfaz de Usuario:** Java Swing en resolución panorámica fija de 1280x720 simulando la tablet de mesa en modo kiosco (`P01` a `P08`).

---

## 📋 Requisitos Previos

1. **Java Development Kit (JDK):** Versión 17 o superior.
2. **Apache Maven:** Versión 3.8+ instalada y accesible en el sistema.
3. **MySQL Server:** Versión 8.0 o superior en ejecución (puerto por defecto: `3306`).

---

## 🚀 Puesta en Marcha

### 1. Inicialización de la Base de Datos
Ejecuta el script SQL en tu gestor de base de datos preferido (MySQL Workbench, DBeaver o línea de comandos MySQL):

```bash
mysql -u root -p < docs/modelo-datos/BD.sql
```

El script creará automáticamente la base de datos `eatfit_db`, las 10 tablas relacionales con sus restricciones de integridad (`CHECK`, `FOREIGN KEY`, `UNIQUE`) e insertará los datos semilla (7 alérgenos, 12 ingredientes en las 5 categorías, 3 platos fijos, recetas base y el administrador inicial `admin` con PIN/contraseña `1234`).

### 2. Configuración de Credenciales
Crea una copia del archivo de ejemplo en el directorio de recursos:

* **Origen:** `src/main/resources/config.properties.example`
* **Destino:** `src/main/resources/config.properties`

Ajusta tus credenciales locales en `src/main/resources/config.properties`:
```properties
db.url=jdbc:mysql://localhost:3306/eatfit_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
db.user=root
db.password=tu_contraseña

gemini.api.key=tu_api_key_de_gemini
gemini.model=gemini-2.5-flash
```
> ⚠️ **Nota de Seguridad:** El archivo `config.properties` contiene credenciales sensibles y se encuentra ignorado en `.gitignore`. Nunca lo subas al repositorio remoto.

### 3. Compilación del Proyecto
Para compilar las fuentes y verificar las dependencias con Maven:

```bash
mvn compile
```

### 4. Ejecutar la aplicación
Con MySQL encendido y `config.properties` configurado:

```bash
mvn compile exec:java
```

También se puede abrir el proyecto en el IDE y ejecutar la clase `com.eatfit.Main`. El panel de administración se abre desde la pantalla de bienvenida con el usuario `admin` y el PIN `1234` (cámbialo antes de usar la aplicación en un entorno real).

---

## 🧪 Pruebas, cobertura y calidad

| Qué | Comando | Resultado |
|-----|---------|-----------|
| Pruebas unitarias y Mockito (no necesitan MySQL ni internet) | `mvn clean test` | 142 pruebas (las 4 de integración se omiten si no hay MySQL) |
| Pruebas de integración con MySQL real | `mvn test -Dtest=ComandaMySQLIntegracionTest -Dtest.db.password=TU_CLAVE` | 4 pruebas (IT01–IT04) |
| Informe de cobertura JaCoCo | se genera con `mvn clean test` | `target/site/jacoco/index.html` |
| Análisis estático SpotBugs | `mvn compile spotbugs:check` (ventana: `mvn spotbugs:gui`) | `target/spotbugsXml.xml` |

**Dónde está cada prueba** (`src/test/java/com/eatfit/`):

* **JUnit 5:** `model/BolPersonalizadoTest`, `model/PlatoFijoDisponibilidadTest`, `service/CalculadoraNutricionalServiceTest`, `service/ComandaServiceTest`, `service/AuthServiceTest`, `controller/BolBuilderControllerTest` y `controller/KioscoControllerStockAcumuladoTest` (regresión del error DEF-01).
* **Mockito:** `service/AsistenteIAServiceMockitoTest` (API de Gemini simulada), `service/CatalogoServiceMockitoTest`, `controller/KioscoControllerMockitoTest` y `controller/AdminControllerMockitoTest`.
* **Integración:** `integracion/ComandaMySQLIntegracionTest`. Usa una base de datos **aparte**, `eatfit_test`, que crea desde `docs/modelo-datos/BD.sql` antes de cada prueba y borra al terminar. **Nunca toca `eatfit_db`.** Toma el usuario y la contraseña de `config.properties` o de `-Dtest.db.user` / `-Dtest.db.password` (y `-Dtest.db.host`, por defecto `localhost:3306`). Si no hay MySQL, las pruebas se marcan como omitidas y el build sigue en verde.
* **Datos de prueba:** `support/DatosPrueba` y `support/FakeDAOs` (DAO en memoria). `src/test/resources/config.properties` lleva una clave de Gemini **ficticia** y una URL de base de datos que no existe, para que ninguna prueba unitaria pueda llegar a datos reales.

La documentación de las pruebas está en `docs/PLAN_DE_PRUEBAS.md` y en `docs/Documento_de_Pruebas_y_Detección_de_Errores.docx` (diseño, pruebas, JaCoCo, depuración, análisis estático, auditoría de seguridad y registro de uso de IA).

---

## 📁 Estructura del Repositorio

```text
EatFitRestaurant/
├── docs/                      # Documentación completa de análisis y diseño
│   ├── analisis-diseno.md     # Documento general de especificación
│   ├── casos-uso.md           # Casos de uso expandidos
│   ├── requisitos.md          # Requisitos funcionales (RF), no funcionales (RNF) y reglas (RN)
│   ├── modelo-datos/          # Diagrama E-R y script SQL maestro (BD.sql)
│   ├── uml/                   # Diagrama de clases y arquitectura MVC
│   └── wireframes/            # Especificación de pantallas P01 a P08 y enlaces a Figma
├── src/
│   ├── main/
│   │   ├── java/com/eatfit/
│   │   │   └── util/          # ConfigLoader y DatabaseConnection
│   │   └── resources/
│   │       └── config.properties.example # Plantilla de configuración
│   └── test/java/com/eatfit/  # JUnit 5, Mockito e integración con MySQL
├── pom.xml                    # Build Maven: dependencias, JUnit, Mockito, JaCoCo y SpotBugs
├── spotbugs-exclude.xml       # Avisos de SpotBugs revisados y descartados con justificación
├── .gitignore                 # Filtro de artefactos compilados y credenciales
└── README.md                  # Este documento
```

---

## 🗺️ Plan de Desarrollo Incremental

- [x] **Paso 1: Entorno, Seguridad y Base de Datos** (Maven, utilidades de conexión, script SQL y configuración).
- [x] **Paso 2: Capa del Modelo (`com.eatfit.model`)** (POJOs del dominio, `LineaBol`, alérgenos y reglas de cálculo).
- [x] **Paso 3: Capa de Acceso a Datos (`com.eatfit.dao`)** (Interfaces e implementaciones JDBC puro con `PreparedStatement`).
- [x] **Paso 4: Capa de Servicios (`com.eatfit.service`)** (Lógica de negocio, validaciones RN-01/RN-03 y cliente Gemini AI).
- [x] **Paso 5: Capa de Controladores (`com.eatfit.controller`)** (Coordinación de eventos y orquestación de flujos).
- [x] **Paso 6: Capa de Vista (`com.eatfit.view`) y Main** (Pantallas Swing táctiles 1280x720, P01 a P10, modo Claro/Oscuro y punto de entrada).
- [x] **Paso 7: Pruebas y calidad** (JUnit 5, Mockito, integración con MySQL, JaCoCo, SpotBugs y auditoría de seguridad).
