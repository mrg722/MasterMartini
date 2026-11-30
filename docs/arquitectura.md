# Arquitectura del proyecto

Este documento explica cómo está organizado Master Martini y por qué.

## La regla que ordena todo

La dependencia va en una sola dirección y nunca al revés:

```
             USUARIO
                │
                ▼
       ┌─────────────────┐
       │       VIEW      │   Pantallas en Compose.
       │                 │   Muestran datos y reciben toques.
       └────────┬────────┘
                │
                ▼
       ┌─────────────────┐
       │    VIEWMODEL    │   Guarda el estado de la pantalla
       │                 │   y decide qué operaciones hacer.
       └────────┬────────┘
                │
                ▼
       ┌─────────────────┐
       │     DATA        │   Repositorios, modelos,
       │                 │   DataStore y la API.
       └─────────────────┘
```

De ahí salen cuatro reglas concretas, que se pueden comprobar con una búsqueda de texto:

| Regla | Cómo se comprueba |
|---|---|
| `data/` y `viewmodel/` no conocen la interfaz | `grep -rn "import cl.duoc.mastermartini.ui" data/ viewmodel/` no devuelve nada |
| Los modelos no conocen Compose | `grep -rn "androidx.compose" data/` no devuelve nada |
| Las pantallas no tocan el almacenamiento | `grep -rn "PreferenciasUsuario" ui/ MainActivity.kt` no devuelve nada |
| Los ViewModels no conocen la implementación concreta | `grep -rn "data.local" viewmodel/` no devuelve nada |

## Capas

### Modelos — `data/model/`

Solo describen información. No saben que existen las pantallas ni Compose.

| Clase | Qué representa |
|---|---|
| `Receta` | Una receta con sus ingredientes, pasos y videos |
| `PasoPreparacion` | Un paso de la preparación: título y detalle |
| `Curso` y `ClaseCurso` | Una ruta de aprendizaje y cada una de sus clases |
| `VideoReceta` | Un video de YouTube: identificador, canal y duración |
| `PerfilUsuario` | Los datos de la persona |
| `Interest` | Un interés de cocina, solo con identificador y nombre |
| `TemaApp` | La apariencia elegida |
| `OrigenRecetas` | Si el recetario salió del servicio o de la copia local |

`Interest` no guarda el icono ni el color: esos son decisiones de presentación y los elige la
pantalla de intereses.

### Fuentes de datos

- `data/local/PreferenciasUsuario` guarda cuenta, perfil, intereses, favoritas y ajustes en
  Preferences DataStore.
- `data/remote/ApiService` declara los endpoints del recetario y `ProductosApiService` los de la
  consulta de productos. `RetrofitInstance` arma un cliente para cada uno.

La aplicación consume dos servicios distintos, a propósito:

| Servicio | Qué entrega | Quién lo mantiene |
|---|---|---|
| El microservicio de `servidor/` | El recetario | El propio proyecto |
| Open Food Facts | La ficha de un producto por su código de barras | Un tercero |

El de productos lleva su propio cliente de OkHttp, con más tiempo de espera porque sale a internet
y con una cabecera `User-Agent` que identifica a la aplicación, porque ese servicio la exige.

### Repositorios — `data/repository/`

Son el único lugar que sabe de dónde vienen los datos.

| Repositorio | Qué entrega |
|---|---|
| `RecetasRepository` | El recetario y las búsquedas sobre él. Intenta el servicio y, si no responde, usa la copia local |
| `AlmacenRecetas` | Guarda en memoria el recetario vigente y de dónde salió |
| `RecetasLocales` | La copia de recetas que viaja dentro de la aplicación |
| `CursosRepository` | Arma los cursos a partir de las recetas que haya en ese momento |
| `InteresesRepository` | El catálogo de intereses del onboarding |
| `UsuarioRepository` | Cuenta, sesión, perfil, intereses elegidos, favoritas y ajustes |
| `FotoPerfilRepository` | Los archivos de la foto de perfil |
| `ProductosRepository` | La ficha de un producto, traducida del servicio público al modelo propio |

### ViewModels — `viewmodel/`

Cada uno expone un `StateFlow` con una `data class` de estado. Los que dependen de un dato de la
ruta lo leen con `SavedStateHandle`, que Navigation Compose rellena solo.

| ViewModel | Pantalla |
|---|---|
| `AppViewModel` | Apariencia y sesión, para la actividad y el grafo |
| `RegistroViewModel` | Registro |
| `InteresesViewModel` | Selección de intereses |
| `CatalogoViewModel` | Catálogo, búsqueda, filtros y favoritas |
| `CursosViewModel` | Listado de cursos |
| `DetalleCursoViewModel` | Detalle de un curso |
| `DetalleRecetaViewModel` | Ficha de una receta |
| `PreparacionViewModel` | Preparación paso a paso |
| `ReproductorVideoViewModel` | Reproductor |
| `PerfilViewModel` | Resumen del perfil |
| `EditarPerfilViewModel` | Edición del perfil y la foto |
| `AjustesViewModel` | Apariencia, notificaciones y cuenta |
| `ProductoViewModel` | Consulta de un producto por su código de barras |

### Interfaz — `ui/`

`components/` tiene las piezas reutilizables, `theme/` la paleta y la tipografía, `navigation/` las
rutas y el grafo, y `screens/` una carpeta por pantalla.

`MartiniNavGraph` solo navega: recibe el estado de sesión desde `AppViewModel` y cada destino que
necesita un dato de la ruta se lo pide a su propio ViewModel.

## Cómo llegan las recetas

```
CatalogScreen
     │  observa el estado
     ▼
CatalogoViewModel
     │  pide actualizar
     ▼
RecetasRepository
     │  1. prueba http://10.0.2.2:8080/api/recetas
     │  2. prueba http://127.0.0.1:8080/api/recetas
     │  3. si ninguna responde, usa RecetasLocales
     ▼
AlmacenRecetas  ──►  guarda el recetario y su origen
```

Cuando el servicio responde, el catálogo muestra *actualizado desde el servidor* bajo el título.
Cuando no, la aplicación funciona igual con su copia incluida: nunca queda vacía.

## Por qué el almacén es inyectable

`RecetasRepository` recibe su `AlmacenRecetas` por constructor. En la aplicación todos comparten
`AlmacenRecetas.compartido`, para que todas las pantallas vean lo mismo. En las pruebas cada caso
crea el suyo, así no se pisan entre ellos.

Lo mismo con `ApiService`: el repositorio recibe la lista de servicios por constructor, y las
pruebas le pasan uno simulado con MockK en vez de salir a la red.

## El microservicio

Está en `servidor/`, es un proyecto Gradle independiente y no forma parte de la compilación de la
aplicación. Expone tres endpoints:

| Endpoint | Qué devuelve |
|---|---|
| `GET /api/estado` | El nombre del servicio y cuántas recetas tiene |
| `GET /api/recetas` | El recetario completo |
| `GET /api/recetas/{id}` | Una receta, o 404 si no existe |

Los nombres de los campos del JSON calzan con los del modelo `Receta` de la aplicación, que es lo
que permite que Gson los mapee sin configuración adicional.
