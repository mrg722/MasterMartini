# Master Martini · Servidor de recetas

Microservicio REST que entrega el recetario de cocina chilena que consume la app Android
**Master Martini** (asignatura DSY1105, Duoc UC). Las cinco recetas viven en memoria, así que
no hace falta base de datos ni configuración extra para levantarlo.

- Spring Boot 3.5.16, Java 21, Gradle (empaquetado `jar`).
- Proyecto Gradle independiente: no forma parte del build del módulo Android.

## Cómo levantarlo en Windows

Desde la carpeta `servidor`, con `JAVA_HOME` apuntando al JDK 21:

```bat
set JAVA_HOME=C:\ProgramacionApp\Java\jdk-21
gradlew.bat bootRun
```

Para generar el `jar` y ejecutarlo aparte:

```bat
set JAVA_HOME=C:\ProgramacionApp\Java\jdk-21
gradlew.bat build
java -jar build\libs\mastermartini-servidor-0.0.1-SNAPSHOT.jar
```

El servidor queda escuchando en el puerto **8080**: `http://localhost:8080/`.

## Endpoints

| Método | Ruta                 | Respuesta                                                        |
|--------|----------------------|------------------------------------------------------------------|
| GET    | `/api/recetas`       | Arreglo JSON con las cinco recetas completas.                    |
| GET    | `/api/recetas/{id}`  | La receta solicitada; `404` si el id no existe.                  |
| GET    | `/api/estado`        | `{"servicio":"mastermartini-servidor","recetas":5}` para probar que está vivo. |

Ids disponibles: `empanadas_pino`, `porotos_granados`, `pastel_choclo`, `cazuela_vacuno`,
`charquican`.

Cada receta trae `id`, `titulo`, `minutos`, `dificultad`, `descripcion`, `ingredientes`,
`pasos` (cada uno con `titulo` y `detalle`), `video` y `videoComplementario` (que puede
venir en `null`). El JSON se entrega en UTF-8, por lo que las tildes llegan tal cual.

## Cómo alcanzarlo desde Android

- **Emulador:** el PC no es `localhost` para el emulador. Usa `http://10.0.2.2:8080/`.
- **Teléfono físico:** conéctalo a la misma red Wi-Fi del PC y usa la IP local del PC,
  por ejemplo `http://192.168.1.15:8080/` (revisa la tuya con `ipconfig`). Puede que haya
  que permitir el puerto 8080 en el Firewall de Windows.

## Estructura

```
servidor/
├── build.gradle
├── settings.gradle
└── src/main/java/cl/duoc/mastermartini/servidor/
    ├── MastermartiniServidorApplication.java
    ├── modelo/        (Receta, PasoPreparacion, VideoReceta, EstadoServicio)
    ├── repositorio/   (RecetaRepositorio: las recetas en memoria)
    └── controlador/   (RecetaControlador: los endpoints REST)
```
