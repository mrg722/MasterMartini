# Master Martini

Plataforma móvil de contenidos técnicos para **Master Martini Chile SPA**,
comercializadora de insumos para alimentos.

La aplicación entrega recetas, cursos de especialidad y fichas de insumos a
clientes y prospectos del rubro gastronómico: panaderías, pastelerías,
chocolaterías, casinos y restaurantes. Cada receta muestra los insumos de la
empresa que utiliza, que es el sentido del producto: **contenidos de valor
vinculados a sus productos**.

Proyecto académico de la asignatura **DSY1105 Desarrollo de Aplicaciones
Móviles**, Duoc UC. Es un MVP, no una aplicación productiva.

---

## Qué hace la aplicación

- **Catálogo.** 18 recetas técnicas repartidas en 9 especialidades, cada una con
  su video, sus pasos de preparación y los insumos que usa.
- **Buscador.** Por texto, por especialidad o solo recetas vegetarianas. El
  filtro lo resuelve la base de datos del servicio, no el teléfono.
- **Cursos.** 5 rutas de aprendizaje con sus clases enlazadas a recetas.
- **Preparación paso a paso.** El avance se guarda en el servicio, así la
  persona retoma donde quedó.
- **Perfil de negocio.** Nombre, correo, teléfono, dirección, RUT de empresa,
  rubro y tamaño, para segmentar a los clientes.
- **Encuesta de intereses** por especialidad.
- **Accesibilidad.** Tres tamaños de letra y modo de alto contraste, además del
  tema claro y oscuro.
- **Sin conexión.** Si el servicio no responde, la aplicación usa una copia
  reducida del catálogo y avisa de dónde salieron los datos.

---

## Arquitectura

```
┌──────────────┐   GET recetas, categorías,    ┌───────────┐      ┌──────────────┐
│  Aplicación  │   productos, cursos           │  Servicio │      │  Base H2     │
│   Android    │ ────────────────────────────► │  Spring   │ ───► │  9 tablas    │
│   Compose    │ ◄──────────────────────────── │   Boot    │ ◄─── │              │
│              │   POST avance de preparación  └───────────┘      └──────────────┘
└──────┬───────┘
       │ GET ficha del video
       ▼
  oEmbed de YouTube
```

Dentro de la aplicación, las dependencias van en una sola dirección:

```
UI (Compose)  →  ViewModel  →  Repository  →  Modelos, DataStore y Retrofit
```

- Los modelos no conocen Compose ni ViewModels.
- Las pantallas no tocan DataStore ni Retrofit.
- El grafo de navegación solo navega.

El detalle está en [docs/arquitectura.md](docs/arquitectura.md).

### Estructura

```
app/src/main/java/cl/duoc/mastermartini/
├── data/
│   ├── local/        PreferenciasUsuario (DataStore, 18 claves)
│   ├── model/        Receta, Categoria, Producto, Curso, PerfilUsuario,
│   │                 AvancePreparacion, FichaVideo, TemaApp, TamanoTexto
│   ├── remote/       ApiService (nuestro servicio), VideosApiService (YouTube)
│   ├── repository/   Recetas, Cursos, Preparacion, Videos, Usuario, Intereses
│   └── validation/   ValidadorRegistro, ValidadorPerfil
├── ui/
│   ├── components/   Componentes reutilizables de Material 3
│   ├── navigation/   13 rutas y el grafo
│   ├── screens/      14 pantallas
│   └── theme/        Paleta, tipografía y formas
└── viewmodel/        13 ViewModels, todos con StateFlow

servidor/src/main/java/cl/duoc/mastermartini/servidor/
├── controlador/      CatalogoControlador, PreparacionControlador
├── entidad/          7 entidades JPA
├── modelo/           DTOs de respuesta
├── repositorio/      5 repositorios Spring Data
└── servicio/         Mapeador y carga inicial del catálogo
```

---

## Tecnologías

| Capa | Qué se usa |
|---|---|
| Interfaz | Kotlin, Jetpack Compose, Material 3 |
| Navegación | Navigation Compose |
| Estado | ViewModel + StateFlow |
| Almacenamiento local | Preferences DataStore |
| Red | Retrofit 2.11 + Gson + OkHttp |
| Servicio | Spring Boot 3.5.16, Java 21 |
| Persistencia | Spring Data JPA + H2 en archivo |
| Pruebas | Kotest, JUnit 5, MockK, coroutines-test, Compose UI Test |

---

## Requisitos

- Android Studio con JDK 21 o superior.
- Un emulador o un teléfono con Android 8.0 (API 26) o superior.
- Para el servicio, JDK 21.

---

## Cómo ejecutar

### 1. El microservicio

```bash
cd servidor
./gradlew bootRun
```

Queda escuchando en `http://localhost:8080`. La primera vez crea la base H2 en
`servidor/datos/` y la llena con el catálogo. Para comprobarlo:

```bash
curl http://localhost:8080/api/estado
```

La consola web de la base, para ver las tablas, está en
`http://localhost:8080/h2` (usuario y contraseña: `mastermartini`).

### 2. La aplicación

Abrir el proyecto en Android Studio y pulsar **Run**. O por consola:

```bash
./gradlew installDebug
```

### 3. Que la aplicación alcance el microservicio

Desde el emulador, el equipo se ve como `10.0.2.2`. Si el cortafuegos bloquea
esa ruta, la aplicación intenta una segunda dirección que funciona con:

```bash
adb reverse tcp:8080 tcp:8080
```

En un teléfono físico hay que usar la dirección del equipo en la red local.

**Si el servicio no está levantado la aplicación igual funciona**: muestra una
copia reducida del catálogo y lo dice en pantalla.

---

## Endpoints del servicio

| Método | Ruta | Qué entrega |
|---|---|---|
| GET | `/api/categorias` | Las 9 especialidades con su conteo |
| GET | `/api/productos` | Los insumos; acepta `?categoria=` |
| GET | `/api/recetas` | Las recetas; acepta `?buscar=`, `?categoria=`, `?vegetariana=` |
| GET | `/api/recetas/vegetarianas` | Solo las aptas para cocina vegetariana |
| GET | `/api/recetas/{id}` | Ficha con pasos, ingredientes e insumos |
| GET | `/api/cursos` | Los cursos; acepta `?categoria=` |
| GET | `/api/cursos/{id}` | Curso con sus clases |
| GET | `/api/preparaciones/{usuario}` | Avance guardado |
| POST | `/api/preparaciones` | Guarda el avance de una preparación |
| GET | `/api/estado` | Salud del servicio y conteos |

---

## Cómo correr las pruebas

```bash
./gradlew testDebugUnitTest          # 43 pruebas unitarias
./gradlew connectedDebugAndroidTest  # 2 pruebas de interfaz, con el emulador abierto
cd servidor && ./gradlew test        # 1 prueba de contexto del servicio
```

| Suite | Qué comprueba |
|---|---|
| `ValidacionNegocioTest` | RUT con módulo 11, teléfono, dirección, rubro y tamaño |
| `ValidacionFormulariosTest` | Nombre, correo, contraseña y fecha de nacimiento |
| `AccesibilidadTest` | Tamaños de letra y escalado de la tipografía |
| `CatalogoViewModelTest` | Filtros y estado del catálogo |
| `CatalogoApiTest` | Filtros por especialidad y vegetarianas, con y sin servicio |
| `PreparacionRepositoryTest` | Que el avance se mande al servicio y que no reviente sin él |
| `RecetasRepositoryTest` | Que se use el servicio y que se vuelva a la copia local |
| `CatalogScreenTest` | Que el catálogo se dibuje con su buscador y sus filtros |

---

## Limitaciones conocidas

- La cuenta y la sesión son locales: no hay autenticación contra un servidor.
- El interruptor de notificaciones guarda la preferencia, pero la aplicación no
  envía avisos.
- Los cursos no llevan seguimiento de avance ni certificados.
- La base de datos del servicio es H2 en archivo, pensada para el prototipo.
- El contenido del catálogo es **ficticio**, como exige el caso: los insumos son
  verosímiles del rubro pero no corresponden al catálogo comercial real.
- La identidad visual es propia del prototipo: el socio formador no entregó
  colores ni logotipo corporativos.

---

## Sobre el material audiovisual

Las recetas enlazan videos públicos de YouTube. La aplicación no los descarga ni
los aloja: guarda el identificador y los reproduce desde YouTube, dando el
crédito del canal. Antes de mostrarlos comprueba contra el servicio oEmbed que
siguen publicados.

El detalle está en [docs/creditos-imagenes.md](docs/creditos-imagenes.md).

---

## Documentación

| Documento | Para qué |
|---|---|
| [docs/arquitectura.md](docs/arquitectura.md) | Las capas y la regla de dependencias |
| [docs/apk-firmado.md](docs/apk-firmado.md) | Cómo generar el APK firmado |
| [docs/creditos-imagenes.md](docs/creditos-imagenes.md) | Créditos del material audiovisual |
| `entregables/` | Manual de uso, documento de demostrables y presentación |
