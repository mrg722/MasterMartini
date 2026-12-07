# Arquitectura

## Las tres capas del sistema

```
┌─────────────────┐                        ┌──────────────┐      ┌─────────────┐
│   Aplicación    │  GET recetas           │  Servicio    │      │  Base H2    │
│   Android       │  GET categorías        │  Spring Boot │      │  en archivo │
│   Kotlin        │  GET productos         │              │      │             │
│   Compose       │  GET cursos            │  Spring Web  │ ───► │  9 tablas   │
│   Material 3    │ ─────────────────────► │  Spring Data │ ◄─── │             │
│                 │                        │  JPA         │      │             │
│                 │  POST preparaciones    │              │      │             │
│                 │ ─────────────────────► │              │      │             │
└────────┬────────┘                        └──────────────┘      └─────────────┘
         │
         │  GET oembed  (único servicio de terceros)
         ▼
   youtube.com/oembed
```

La aplicación consume **un solo origen de contenido**: el microservicio propio.
La consulta a YouTube no trae contenido del catálogo; solo confirma que el video
de una receta sigue publicado y entrega el nombre real del canal.

---

## MVVM dentro de la aplicación

La regla es que las dependencias van en una sola dirección y nunca de vuelta:

```
  UI (Compose)
      │  observa el estado, avisa de los toques
      ▼
  ViewModel
      │  pide y guarda datos
      ▼
  Repository
      │  decide de dónde sale cada cosa
      ├──────────────► Retrofit  (servicio y YouTube)
      ├──────────────► DataStore (preferencias del dispositivo)
      └──────────────► Modelos y copia local
```

### Lo que cada capa tiene prohibido

| Capa | No puede |
|---|---|
| Modelos | Conocer Compose, pantallas ni ViewModels |
| Pantallas | Tocar DataStore, Retrofit o listas de datos |
| ViewModels | Dibujar o navegar |
| Grafo de navegación | Leer o escribir datos |

### Cómo se comprueba

Son búsquedas de texto sobre el proyecto que deben dar cero resultados:

```bash
grep -rl "androidx.compose" app/src/main/java/cl/duoc/mastermartini/data/model/
grep -rl "DataStore\|preferencesDataStore" app/src/main/java/cl/duoc/mastermartini/ui/
grep -rl "Retrofit\|ApiService" app/src/main/java/cl/duoc/mastermartini/ui/
grep -rl "Repository" app/src/main/java/cl/duoc/mastermartini/ui/navigation/
```

---

## Cómo viaja un dato, de punta a punta

Ejemplo: la persona avanza un paso en la preparación de una receta.

1. `PreparacionScreen` detecta el toque en **Siguiente** y llama a
   `modelo.pasoSiguiente()`. No sabe nada más.
2. `PreparacionViewModel` adelanta el paso en su `StateFlow` y le pide a
   `PreparacionRepository` que lo registre.
3. `PreparacionRepository` arma la solicitud y la manda por Retrofit al
   endpoint `POST /api/preparaciones`.
4. `PreparacionControlador` recibe el JSON, lo valida y se lo pasa a
   `PreparacionUsuarioRepositorio`.
5. Spring Data JPA escribe la fila en la tabla `preparacion_usuario` de H2.
6. El servicio responde con el avance guardado.
7. El ViewModel actualiza el estado con el aviso correspondiente.
8. La pantalla, que estaba observando el `StateFlow`, se redibuja sola.

La pantalla nunca supo que había una base de datos.

---

## Modelo de datos del servicio

| Tabla | Para qué |
|---|---|
| `categoria` | Las 9 especialidades del catálogo |
| `producto` | Los insumos de la empresa |
| `receta` | La ficha de cada preparación |
| `paso_preparacion` | Los pasos numerados de cada receta |
| `receta_ingrediente` | Los ingredientes de cada receta |
| `receta_producto` | **Une cada receta con los insumos que usa** |
| `curso` | Las rutas de aprendizaje |
| `clase` | Las clases de cada curso, enlazadas a recetas |
| `preparacion_usuario` | En qué paso va cada persona |

`receta_producto` es la tabla que materializa la frase del caso: «contenidos de
valor vinculados a sus productos».

---

## Qué pasa cuando el servicio no responde

`RecetasRepository` intenta las direcciones conocidas en orden. Si ninguna
contesta, no propaga el error: devuelve la copia reducida del catálogo que viaja
dentro de la aplicación y marca el origen como local. El catálogo lo dice en
pantalla, así la persona sabe que está viendo datos guardados.

Lo mismo con el avance de preparación: si no se puede guardar, la pantalla lo
avisa y la preparación sigue funcionando en el teléfono.

---

## Decisiones y por qué

| Decisión | Razón |
|---|---|
| H2 en archivo y no PostgreSQL | Para que el servicio se levante sin instalar nada |
| Carga inicial en Java y no `data.sql` | Las relaciones entre entidades quedan más claras |
| Filtros resueltos en el servidor | Enviar solo lo que calza en vez del catálogo completo |
| Una sola API de contenido | Es lo que pide la arquitectura del caso |
| oEmbed de YouTube | Confirmar los videos sin pedir clave de API |
| Chips en vez de campos de texto para rubro y tamaño | Pensado para usuarios con menos práctica digital |
