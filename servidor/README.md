# Microservicio de Master Martini

Servicio REST que entrega el catálogo de contenidos de **Master Martini Chile SPA**:
especialidades, insumos, recetas y cursos. Además guarda el avance de preparación
que la aplicación Android le manda.

Asignatura DSY1105, Duoc UC. Es un proyecto Gradle independiente del proyecto
Android: se compila y se ejecuta por separado.

---

## Cómo levantarlo

```bash
cd servidor
./gradlew bootRun
```

Queda escuchando en `http://localhost:8080`.

La primera vez crea la base de datos en `servidor/datos/` y la llena con el
catálogo. En los arranques siguientes **no vuelve a cargarla**: la base vive en
un archivo y los datos se conservan.

Para comprobar que está arriba:

```bash
curl http://localhost:8080/api/estado
```

```json
{"servicio":"mastermartini-servidor","baseDatos":"H2 en archivo",
 "categorias":9,"productos":16,"recetas":18,"cursos":5}
```

### Si quieres empezar de cero

Borra la carpeta `servidor/datos/` con el servicio apagado. Al siguiente arranque
se vuelve a crear y a llenar.

---

## La base de datos

**H2 en modo archivo**, en `servidor/datos/mastermartini.mv.db`. Se eligió así
para que el servicio se levante sin instalar ningún motor de base de datos.

Las tablas las crea Hibernate a partir de las entidades (`ddl-auto=update`); no
hay scripts SQL ni migraciones.

| Tabla | Para qué | Filas |
|---|---|---|
| `categoria` | Las especialidades del catálogo | 9 |
| `producto` | Los insumos de la empresa | 16 |
| `receta` | La ficha de cada preparación | 18 |
| `paso_preparacion` | Los pasos numerados de cada receta | 63 |
| `receta_ingrediente` | Los ingredientes en texto de cada receta | 62 |
| `receta_producto` | Une cada receta con los insumos que usa | 27 |
| `curso` | Las rutas de aprendizaje | 5 |
| `clase` | Las clases de cada curso | 13 |
| `preparacion_usuario` | En qué paso va cada persona | variable |

`receta_producto` es la tabla que conecta el contenido con el catálogo
comercial, que es el sentido del caso.

### La consola web

Con el servicio corriendo, `http://localhost:8080/h2`.

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:file:./datos/mastermartini` |
| Usuario | `mastermartini` |
| Contraseña | `mastermartini` |

Sirve para mostrar las tablas en vivo. **Queda abierta sin autenticación**, que
es aceptable en un prototipo de asignatura pero no lo sería en producción.

---

## Endpoints

Todos cuelgan de `/api`. Los `{id}` de las rutas son el **código** de la entidad
(por ejemplo `bombon_relleno`), no su identificador numérico.

| Método | Ruta | Parámetros | Devuelve |
|---|---|---|---|
| GET | `/api/estado` | — | Salud del servicio y conteos |
| GET | `/api/categorias` | — | Las 9 especialidades, con su conteo de recetas y cursos |
| GET | `/api/productos` | `categoria` | Los insumos |
| GET | `/api/productos/{id}` | — | Ficha de un insumo |
| GET | `/api/recetas` | `buscar`, `categoria`, `vegetariana` | Las recetas |
| GET | `/api/recetas/vegetarianas` | — | Solo las aptas para cocina vegetariana |
| GET | `/api/recetas/{id}` | — | Ficha con pasos, ingredientes e insumos |
| GET | `/api/cursos` | `categoria` | Los cursos |
| GET | `/api/cursos/{id}` | — | Curso con sus clases en orden |
| GET | `/api/preparaciones/{usuario}` | — | Todo el avance guardado de una persona |
| GET | `/api/preparaciones/{usuario}/{receta}` | — | Avance en una receta puntual |
| POST | `/api/preparaciones` | cuerpo JSON | Guarda el avance |

### Sobre los filtros de `/api/recetas`

Se evalúan **en orden y son excluyentes**: primero `buscar`, luego `categoria`,
luego `vegetariana`. Si mandas dos a la vez, solo manda el primero de esa lista.
Sin ningún parámetro devuelve el catálogo completo.

### La búsqueda

`?buscar=texto` busca en el título de la receta, en su descripción y **en el
nombre de los insumos que usa**, sin distinguir mayúsculas y en cualquier parte
de la palabra. La resuelve la base de datos, no el teléfono.

```bash
curl "http://localhost:8080/api/recetas?buscar=cobertura"
```

Devuelve tres recetas: el bombón y la tableta porque lo dice su descripción, y
la galleta rellena porque uno de sus insumos se llama «Cobertura semiamarga 58%».

### El POST de preparación

Es la única escritura del servicio. La aplicación lo llama cada vez que la
persona avanza un paso.

```bash
curl -X POST http://localhost:8080/api/preparaciones \
  -H "Content-Type: application/json" \
  -d '{"usuario":"martin@example.com","receta":"bombon_relleno","pasoActual":2,"completada":false}'
```

Si ya existe un registro para ese usuario y esa receta, lo actualiza; si no, lo
crea. Hay una restricción de unicidad sobre `(usuario, receta_codigo)` que lo
garantiza.

### Códigos de error

| Situación | Código |
|---|---|
| Receta, curso o insumo que no existe | 404 |
| Avance sobre una receta que no está en el catálogo | 404 |
| Cuerpo del POST incompleto o inválido | 400 |
| Categoría que no existe en un filtro | 200 con lista vacía |

---

## Estructura del proyecto

```
servidor/src/main/java/cl/duoc/mastermartini/servidor/
├── MastermartiniServidorApplication.java   punto de entrada
├── entidad/      7 entidades JPA
│                 Categoria, Producto, Receta, PasoPreparacion,
│                 Curso, Clase, PreparacionUsuario
├── repositorio/  5 interfaces de Spring Data
│                 CategoriaRepositorio, ProductoRepositorio,
│                 RecetaRepositorio, CursoRepositorio,
│                 PreparacionUsuarioRepositorio
├── modelo/       los objetos que viajan en el JSON, todos records
├── controlador/  CatalogoControlador (lecturas)
│                 PreparacionControlador (lectura y escritura del avance)
└── servicio/     Mapeador     traduce entidades a JSON
                  CargaInicial llena la base la primera vez
```

### Por qué hay un mapeador

Las entidades JPA no se serializan directamente. `Mapeador` las traduce a los
objetos de `modelo/`, y eso hace tres cosas: evita que el esquema de la base se
filtre hacia la app, corta los ciclos de las relaciones, y permite decidir qué
mandar. Por ejemplo, si una receta no tiene video, el campo viaja como `null`
para que la aplicación sepa no dibujar el reproductor.

---

## Tecnologías

| Dependencia | Para qué |
|---|---|
| `spring-boot-starter-web` | Spring MVC y el Tomcat embebido |
| `spring-boot-starter-data-jpa` | JPA, Hibernate y los repositorios |
| `spring-boot-starter-validation` | Las validaciones del cuerpo del POST |
| `com.h2database:h2` | El motor de base de datos |

Spring Boot 3.5.16 sobre Java 21.

---

## Pruebas

```bash
./gradlew test
```

Hay una prueba de contexto: comprueba que la aplicación arranca, que los cinco
repositorios se generan y que Hibernate valida el mapeo de las siete entidades.
Si una anotación estuviera mal puesta, esta prueba fallaría.

Las pruebas usan una base **en memoria** aparte, así no tocan el archivo real.

---

## Lo que este servicio no hace

- No tiene autenticación: cualquiera que alcance el puerto puede consultarlo.
- No tiene paginación: devuelve el catálogo completo.
- La tabla de avance guarda el código de la receta como texto, sin clave foránea.
- El contenido del catálogo es **ficticio**, como exige el caso: los insumos son
  verosímiles del rubro pero no corresponden al catálogo comercial real.
