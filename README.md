# Master Martini

Recetario de cocina chilena con video en cada preparación. Proyecto académico de Desarrollo de
Aplicaciones Móviles (DSY1105), Duoc UC.

**Autor:** Martín Reyes
**Repositorio:** https://github.com/mrg722/MasterMartini
**Planificación:** [Tablero en Trello](https://trello.com/b/ZhIslBEj/mastermartini)

El proyecto tiene dos partes:

| Carpeta | Qué es |
|---|---|
| `app/` | Aplicación Android en Kotlin con Jetpack Compose y Material 3 |
| `servidor/` | Microservicio REST en Spring Boot que entrega el recetario |

Documentación: [manual de uso](docs/manual-de-uso.md) · [arquitectura](docs/arquitectura.md) ·
[cómo generar el APK firmado](docs/apk-firmado.md) · [servidor](servidor/README.md)

---

## Qué hace la aplicación

- **Inicio, registro e intereses.** El registro valida nombre, correo, contraseña, confirmación y
  términos. La selección de intereses se guarda en el teléfono.
- **Catálogo.** Cinco recetas chilenas con buscador por nombre, descripción o ingrediente y filtros
  por todas, con video o favoritas.
- **Ficha y preparación.** Cada receta trae ingredientes, pasos uno a uno y su video.
- **Cursos.** Cuatro rutas de aprendizaje armadas con los mismos videos del recetario.
- **Perfil y ajustes.** Perfil editable con foto desde cámara o galería, apariencia clara u oscura
  y administración de la cuenta local.
- **Recetario desde el servicio.** La aplicación pide las recetas al microservicio; si no responde,
  usa la copia que trae incluida y sigue funcionando igual.
- **Consultar un producto.** Desde el catálogo se puede escribir el código de barras de un envase
  y revisar su marca, su contenido y sus ingredientes.

---

## Arquitectura

La dependencia va siempre en una sola dirección:

```
UI (pantallas, navegación)  →  ViewModel  →  Repository  →  Modelos, DataStore y API
```

- Los modelos no conocen Compose, ni pantallas, ni ViewModels.
- Las pantallas no tocan el almacenamiento ni las listas de datos: piden su estado a un ViewModel.
- El grafo de navegación solo navega.

```
app/src/main/java/cl/duoc/mastermartini/
├── data/
│   ├── model/        Receta, PasoPreparacion, Curso, ClaseCurso, VideoReceta,
│   │                 PerfilUsuario, Interest, TemaApp, OrigenRecetas
│   ├── local/        PreferenciasUsuario (DataStore)
│   ├── remote/       ApiService, ProductosApiService y RetrofitInstance
│   ├── repository/   Recetas, Cursos, Intereses, Usuario, FotoPerfil, AlmacenRecetas
│   └── validation/   ValidadorRegistro y ValidadorPerfil
├── viewmodel/        Uno por pantalla, con su data class de estado y StateFlow
└── ui/
    ├── components/   Piezas visuales reutilizables
    ├── navigation/   Rutas y grafo
    ├── screens/      Una carpeta por pantalla
    └── theme/        Paleta, tipografía y esquemas claro y oscuro
```

El detalle está en [docs/arquitectura.md](docs/arquitectura.md).

---

## Tecnologías

| Para qué | Qué se usa |
|---|---|
| Interfaz | Jetpack Compose, Material 3 |
| Navegación | Navigation Compose |
| Estado | AndroidX ViewModel y StateFlow |
| Almacenamiento local | Preferences DataStore |
| Consumo HTTP | Retrofit con conversor Gson y corrutinas |
| Reproducción de video | WebView con el reproductor embebido de YouTube |
| Pruebas de lógica | Kotest sobre JUnit 5, con MockK y kotlinx-coroutines-test |
| Pruebas de interfaz | Compose UI Test |
| Microservicio | Spring Boot 3.5 con Java 21 |

---

## Requisitos

- Android Studio con el SDK de Android API 37.
- JDK 25 para el demonio de Gradle, según `gradle/gradle-daemon-jvm.properties`. El JBR que viene
  con Android Studio sirve.
- JDK 21 para el microservicio.
- Gradle Wrapper 9.8.2, Android Gradle Plugin 9.4.1 y Kotlin 2.4.21.

---

## Cómo ejecutar

### 1. El microservicio

Desde `servidor/`:

```
gradlew.bat bootRun
```

Queda escuchando en el puerto 8080. Para comprobarlo: `curl http://localhost:8080/api/estado`.

### 2. La aplicación

Desde la raíz del proyecto:

```
gradlew.bat :app:assembleDebug
```

El APK de depuración queda en `app\build\outputs\apk\debug\app-debug.apk`.

### 3. Que la aplicación alcance el microservicio

La aplicación consume dos servicios distintos:

| Servicio | Para qué | Necesita el servidor local |
|---|---|---|
| Microservicio propio, en `servidor/` | Entrega el recetario | Sí |
| [Open Food Facts](https://world.openfoodfacts.org/), base pública y colaborativa de alimentos | Consulta de un producto por su código de barras | No, sale a internet |

Para el microservicio, la aplicación prueba dos direcciones, en este orden:

1. `http://10.0.2.2:8080/` — la forma habitual en que el emulador alcanza el computador.
2. `http://127.0.0.1:8080/` — funciona ejecutando antes:

```
adb reverse tcp:8080 tcp:8080
```

La segunda existe porque, si el cortafuegos de Windows bloquea la primera, la aplicación igual
puede conectarse. Cuando lo logra, bajo el título del catálogo aparece *actualizado desde el
servidor*. Si ninguna responde, el catálogo se muestra con la copia local.

En un teléfono físico hay que reemplazar la dirección por la del computador en la red local.

---

## Cómo correr las pruebas

```
gradlew.bat :app:testDebugUnitTest
```

```
gradlew.bat :app:connectedDebugAndroidTest
```

| Archivo | Qué comprueba | Herramientas |
|---|---|---|
| `ValidacionFormulariosTest` | Reglas de registro y de perfil | JUnit 4 |
| `RecetasRepositoryTest` | Que el repositorio se quede con lo del servicio, que pruebe la dirección siguiente y que vuelva al recetario local | Kotest, MockK, coroutines-test |
| `CatalogoViewModelTest` | Búsqueda, filtros y estado del catálogo | Kotest |
| `ProductosRepositoryTest` | Que traduzca la respuesta del servicio público y distinga "no existe" de "falló la consulta" | Kotest, MockK, coroutines-test |
| `CatalogScreenTest` | Que el catálogo se dibuje con su buscador, sus filtros y sus recetas | Compose UI Test |

Las pruebas unitarias y las de interfaz **no se empaquetan dentro del APK**: corren desde Android
Studio o desde Gradle.

---

## Limitaciones conocidas

Están dichas a propósito, para no presentar como terminado lo que no lo está.

- La cuenta y la sesión son locales. No hay autenticación remota ni verificación de credenciales.
- El interruptor de notificaciones guarda la preferencia, pero la aplicación no envía ni programa
  notificaciones.
- Los cursos agrupan videos de terceros: no hay seguimiento de avance, cuestionarios ni
  certificaciones.
- Al eliminar la cuenta se limpia la referencia a la foto en DataStore, pero el archivo de imagen
  ya copiado a la carpeta privada de la aplicación no se borra.
- La pantalla de intereses no deja premarcados los intereses ya guardados.
- El microservicio guarda las recetas en memoria: no hay base de datos y los datos se reinician
  con el servicio.

---

## Sobre los videos

Los videos no se descargan ni se alojan en el repositorio. La aplicación usa sus identificadores
públicos, las miniaturas de YouTube y enlaces a los canales originales.

La correspondencia entre cada receta y su video fue revisada por título y contenido. La duración es
un dato distinto: solo se indica cuando se pudo confirmar en la fuente.

| Receta | Canal | Correspondencia | Duración |
|---|---|---|---|
| Empanadas de pino | [Javiera Reymont](https://www.youtube.com/watch?v=BaqZU8LIClc) | Verificada | 13 min |
| Porotos granados con mazamorra | [Slucook](https://www.youtube.com/watch?v=PHTveSdrBdk) | Verificada | No confirmada |
| Pastel de choclo | [Jon Michelena](https://youtu.be/ZV4WS3AlAS0) | Verificada | No confirmada |
| Cazuela de vacuno | [Magefesa MGF](https://www.youtube.com/watch?v=Bz2A99mpa8A) | Verificada | No confirmada |
| Charquicán | [Silvana Cocina](https://www.youtube.com/watch?v=Bgob5Lje4Js) | Verificada | Menos de 6 min |

Las empanadas incluyen además un clip complementario de
[Ricky Cocina](https://www.youtube.com/watch?v=OTsHlTlPcAE), declarado como 1 minuto. Es un apoyo
parcial y no reemplaza el tutorial completo.

El detalle de la selección está en [recursos/videos-recetas/README.md](recursos/videos-recetas/README.md).
