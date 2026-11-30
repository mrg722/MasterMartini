# Manual de uso — Master Martini

Master Martini es un recetario de cocina chilena en el que cada preparación tiene su video. La aplicación está hecha en Kotlin con Jetpack Compose y Material 3, y corresponde a un trabajo académico de la asignatura DSY1105 de Duoc UC, desarrollado por Martín Reyes.

Este manual recorre la aplicación en el mismo orden en que la vas a usar: desde que la abres por primera vez hasta los ajustes de la cuenta. Al final hay una sección con las limitaciones de esta versión.

---

## Índice

1. [Pantalla de inicio](#1-pantalla-de-inicio)
2. [Crear tu cuenta](#2-crear-tu-cuenta)
3. [Elegir tus intereses](#3-elegir-tus-intereses)
4. [Catálogo de recetas](#4-catálogo-de-recetas)
5. [Buscar y filtrar](#5-buscar-y-filtrar)
6. [Ficha de una receta](#6-ficha-de-una-receta)
7. [Preparación paso a paso](#7-preparación-paso-a-paso)
8. [Reproductor de video](#8-reproductor-de-video)
9. [Cursos de cocina](#9-cursos-de-cocina)
10. [Tu perfil](#10-tu-perfil)
11. [Editar el perfil y la foto](#11-editar-el-perfil-y-la-foto)
12. [Ajustes](#12-ajustes)
13. [De dónde salen las recetas](#13-de-dónde-salen-las-recetas)
14. [Consultar un producto](#14-consultar-un-producto)
15. [Limitaciones de esta versión](#15-limitaciones-de-esta-versión)

---

## 1. Pantalla de inicio

Al abrir la aplicación verás el logo de Master Martini sobre fondo claro, el nombre en dos líneas, la etiqueta "Cada receta con su video" y un botón grande de color naranjo.

![Pantalla de inicio con el logo de Master Martini y el botón Entrar a mi cuenta](capturas/01-inicio.png)

La aplicación nunca entra sola: siempre tienes que pulsar el botón. Debajo del botón aparece el recordatorio "Toca el botón para entrar a la aplicación."

- Si ya hay una sesión abierta en el teléfono, el botón dice **Entrar a mi cuenta** y te lleva directo al catálogo.
- Si todavía no hay cuenta, el botón te lleva a la pantalla de registro.

---

## 2. Crear tu cuenta

La pantalla se titula **Crea tu cuenta**. Arriba hay un indicador de tres pasos: registro, intereses y catálogo.

Pide cinco cosas:

1. Nombre completo
2. Correo electrónico
3. Contraseña
4. Confirmar contraseña
5. Marcar la casilla "Acepto los términos y condiciones"

La aplicación valida mientras escribes. Lo que falta o está mal queda marcado en rojo: el campo se pinta con borde y texto rojo, aparece un ícono de advertencia a la derecha y abajo se lee el mensaje correspondiente ("Ingresa tu nombre completo", "Ingresa tu correo electrónico", "Ingresa una contraseña", "Confirma tu contraseña"). Si no marcas la casilla, aparece "Debes aceptar los términos y condiciones".

![Formulario de registro con los cuatro campos en rojo y sus mensajes de error](capturas/02-registro-validaciones.png)

Las reglas son:

| Campo | Regla |
|---|---|
| Nombre completo | Al menos 3 caracteres |
| Correo electrónico | Formato de correo válido |
| Contraseña | Al menos 6 caracteres |
| Confirmar contraseña | Idéntica a la anterior |
| Términos y condiciones | Hay que aceptarlos |

Cuando un campo queda correcto, el borde rojo desaparece y a la derecha se muestra un visto bueno verde. Los campos de contraseña tienen un ícono de ojo para mostrar u ocultar lo que escribiste.

![Formulario de registro con los datos completos y los vistos buenos verdes](capturas/03-registro-valido.png)

Con todo correcto y la casilla marcada, toca **Crear cuenta**.

Si ya tienes la cuenta guardada en el teléfono, usa el enlace **Inicia sesión** que está al final, junto a "¿Ya tienes cuenta?".

---

## 3. Elegir tus intereses

Después del registro aparece la pantalla **¿Qué te interesa?**, con seis temas de cocina:

- Recetas saludables
- Cocina fácil
- Alimentación para la salud
- Cocina internacional
- Postres saludables
- Recetas rápidas

![Pantalla de intereses con las seis tarjetas de temas y el botón Continuar desactivado](capturas/04-intereses.png)

Toca las tarjetas que te interesen. Tienes que elegir al menos una: mientras no selecciones ninguna, el botón **Continuar** se ve gris y no responde.

---

## 4. Catálogo de recetas

El catálogo es la pantalla principal. Arriba aparece "Master Martini" y un saludo con tu nombre. Abajo, la barra de navegación con cuatro secciones: **Recetas**, **Cursos**, **Perfil** y **Ajustes**.

![Catálogo de recetas con el buscador, los filtros y la tarjeta de las empanadas de pino](capturas/05-catalogo.png)

El recetario trae cinco recetas chilenas:

- Empanadas de pino
- Porotos granados con mazamorra
- Pastel de choclo
- Cazuela de vacuno
- Charquicán

Bajo el título "Recetas del recetario" se indica cuántas recetas tienen video (por ejemplo, "5 de 5 recetas tienen video").

Cada tarjeta muestra:

- La portada del video, con una insignia verde "Con video" y un botón de reproducción al centro
- El nombre de la receta y una descripción corta
- El tiempo (por ejemplo, 70 min) y la dificultad (por ejemplo, Fácil)
- Un corazón arriba a la derecha para guardar la receta en favoritas

Toca el corazón para guardar o quitar la receta. Toca la tarjeta para abrir la ficha completa.

---

## 5. Buscar y filtrar

El buscador dice "Buscar receta o ingrediente" y busca por nombre, descripción o ingrediente.

Debajo hay tres filtros:

- **Todas**: muestra las cinco recetas
- **Con video**: deja solo las que tienen video
- **Favoritas**: deja solo las que marcaste con el corazón

Al tocar **Favoritas**, el encabezado cambia a "Tus recetas guardadas" y la lista se reduce a lo que guardaste. El corazón de esas tarjetas se ve relleno en rojo.

![Catálogo con el filtro Favoritas activo, mostrando una sola receta guardada](capturas/06-filtro-favoritas.png)

---

## 6. Ficha de una receta

La ficha abre con el nombre de la receta en la barra superior, junto al tiempo y la dificultad. A la derecha de esa barra está el corazón, que guarda o quita la receta de favoritas.

![Ficha de las empanadas de pino con el video, la descripción y la lista de ingredientes](capturas/07-detalle-receta.png)

De arriba hacia abajo encuentras:

1. La portada del video con el botón de reproducción
2. Una tarjeta "VIDEO DE LA RECETA" con el título del video, el canal y su duración (en la captura: "Empanada de pino chilena · receta completa", Javiera Reymont · 13 min)
3. Las etiquetas de tiempo y dificultad
4. **Descripción**
5. **Ingredientes**, con el total arriba (por ejemplo, "6 ingredientes") y la lista marcada con vistos buenos verdes

Algunas recetas incluyen además un clip de apoyo, más corto que el video principal.

Más abajo en la pantalla está el botón **Ver preparación paso a paso**.

---

## 7. Preparación paso a paso

Esta pantalla muestra un paso a la vez. En la barra superior se lee el nombre de la receta y "Paso 1 de 3", y debajo hay una barra de progreso verde más unos puntos que indican en qué paso vas.

![Primer paso de la preparación, con la barra de progreso al inicio y el botón Siguiente](capturas/08-preparacion-paso1.png)

La portada del video queda siempre a la vista, con el enlace **Ver el video completo** debajo. Más abajo, en una tarjeta, aparece el título del paso y su indicación (por ejemplo, "Prepara el pino — Cocina la cebolla y la carne hasta que estén bien cocidas.").

Para avanzar:

1. Lee el paso.
2. Toca **Siguiente** para pasar al que sigue.
3. Toca **Anterior** si necesitas devolverte. En el primer paso solo aparece Siguiente.
4. En el último paso la barra de progreso se completa y el botón cambia a **Finalizar**.

![Tercer y último paso, con la barra de progreso completa y los botones Anterior y Finalizar](capturas/09-preparacion-paso3.png)

---

## 8. Reproductor de video

Al tocar la portada de un video se abre el reproductor dentro de la aplicación. Arriba dice "Video de la receta" y, bajo ese título, el nombre de la receta.

![Reproductor de video cargando, con el botón Abrir en YouTube](capturas/10-reproductor-video.png)

Debajo del reproductor aparece el título del video, el canal al que pertenece y su duración (en la captura: "Preparación del pino en 1 minuto", Canal: Ricky Cocina, 1 min).

Si el canal no permite la reproducción insertada, queda disponible el botón **Abrir en YouTube** para verlo en la aplicación de YouTube o en el navegador.

Al pie se indica que el video pertenece a su canal original: la aplicación solo enlaza contenido publicado por terceros, no lo descarga ni lo redistribuye.

---

## 9. Cursos de cocina

La sección **Cursos** agrupa las mismas recetas en cuatro rutas de aprendizaje, cada una con sus clases con video.

![Listado de los cuatro cursos de cocina con su número de clases y nivel](capturas/11-cursos.png)

Los cursos disponibles son:

| Curso | Clases | Nivel |
|---|---|---|
| Cocina chilena tradicional | 5 clases | Básico |
| Guisos y cazuelas de olla | 3 clases | Básico |
| Horneados chilenos | 2 clases | Intermedio |
| Técnica: el pino paso a paso | 2 clases | Básico |

Toca un curso para ver su detalle. Arriba aparece el nombre, el número de clases, el nivel y la descripción del curso. Luego viene **Clases del curso**, con la nota "Cada clase abre su video dentro de la aplicación".

![Detalle del curso Cocina chilena tradicional con sus clases numeradas](capturas/12-detalle-curso.png)

Cada clase va numerada (1, 2, 3…) y muestra su título, una línea de descripción y la portada del video. Desde ahí puedes:

- Tocar la portada para abrir el video.
- Tocar **Ver la receta completa** para saltar a la ficha de esa receta.

---

## 10. Tu perfil

La sección **Perfil** se titula "Mi perfil" y tiene un engranaje arriba a la derecha que abre los ajustes.

![Perfil con la imagen por defecto, el nombre, el correo y los contadores](capturas/13-perfil.png)

La tarjeta de arriba muestra tu foto (o una silueta gris si todavía no has puesto una), tu nombre, tu correo y dos contadores: **Guardadas** (recetas en favoritas) e **Intereses** (temas que elegiste).

Más abajo, en "Tu cuenta", hay cuatro accesos:

- **Editar perfil** — nombre, correo, foto y preferencias
- **Mis recetas guardadas** — indica cuántas tienes en favoritas
- **Mis intereses** — lista los temas que elegiste
- **Ajustes** — apariencia, notificaciones y cuenta

Al final está la sección "Sobre la aplicación".

---

## 11. Editar el perfil y la foto

La pantalla **Editar perfil** muestra arriba tu foto actual y, debajo, dos botones: **Cámara** y **Galería**.

![Pantalla de editar perfil con la foto, los campos y el botón Guardar cambios](capturas/16-editar-perfil.png)

Para cambiar la foto:

1. Toca **Cámara** para tomar una nueva, o **Galería** para elegir una del teléfono.
2. Acepta el permiso que pida el sistema.
3. La foto nueva reemplaza a la anterior en el círculo de arriba.

Los campos que puedes editar son:

- **Nombre completo**
- **Correo electrónico**
- **Fecha de nacimiento**, en formato dd/mm/aaaa
- **Preferencias alimentarias** (por ejemplo, "Sin restricciones")

Todos se validan mientras escribes y muestran un visto bueno verde cuando quedan correctos. Para terminar, toca **Guardar cambios**.

Al volver, el perfil ya muestra la foto nueva.

![Perfil mostrando la foto cargada por la persona usuaria](capturas/17-perfil-con-foto.png)

---

## 12. Ajustes

La pantalla **Ajustes** ("Apariencia, avisos y cuenta") tiene tres bloques.

![Pantalla de ajustes con apariencia, notificaciones y cuenta](capturas/14-ajustes.png)

### Apariencia

Tres opciones, una sola a la vez:

- **Según el sistema** — sigue la configuración del teléfono
- **Siempre claro** — fondo claro, ideal con mucha luz
- **Siempre oscuro** — fondo oscuro, descansa la vista de noche

Al elegir una, la aplicación cambia de inmediato y aparece un aviso en la parte superior con la opción elegida (por ejemplo, "Apariencia: siempre oscuro").

![La misma pantalla de ajustes con el tema oscuro aplicado](capturas/15-tema-oscuro.png)

### Avisos

Un interruptor de **Notificaciones** ("Avisos de nuevas recetas y cursos"), que puedes activar o desactivar.

### Cuenta

Muestra tu nombre y tu correo, y ofrece:

- **Cerrar sesión** — se conservan tus datos en este dispositivo
- **Eliminar cuenta** — borra perfil, intereses y recetas guardadas

---

## 13. De dónde salen las recetas

La aplicación pide el recetario a un servicio propio que corre en el computador.

Cuando el servicio responde, bajo el título del catálogo aparece el texto **"actualizado desde el servidor"** junto al conteo de recetas con video.

![Catálogo mostrando la leyenda actualizado desde el servidor](capturas/21-catalogo-desde-microservicio.png)

Cuando el servicio no está disponible, la aplicación usa la copia de recetas que trae incluida y funciona igual: el catálogo, los filtros, las fichas, la preparación paso a paso y los cursos siguen operando.

---

## 14. Consultar un producto

En la esquina superior derecha del catálogo hay un botón con un ícono de código de barras. Al tocarlo se abre la pantalla **Consultar un producto**, pensada para revisar qué trae un envase antes de usarlo al cocinar.

1. Escribe el código de barras del producto. El campo solo acepta dígitos.
2. El botón **Buscar producto** se habilita cuando el código tiene al menos ocho dígitos.
3. Tócalo y espera la respuesta.

La ficha muestra el nombre, la marca, el contenido, el código, la nota nutricional y la lista de ingredientes.

![Ficha de un producto consultado por su código de barras](capturas/22-consultar-producto.png)

Los datos vienen de Open Food Facts, una base de datos pública y colaborativa de alimentos, y la aplicación lo indica al pie de la ficha. Como es colaborativa, hay productos que no están registrados o a los que les faltan campos: en esos casos la aplicación lo dice en vez de mostrar un espacio en blanco.

Esta consulta necesita conexión a internet.

---

## 15. Limitaciones de esta versión

Para que no haya sorpresas, estas son las cosas que la aplicación **no** hace en esta versión:

- **La cuenta y la sesión son locales.** Los datos quedan guardados en el teléfono. No hay verificación de credenciales contra ningún servidor.
- **El interruptor de notificaciones solo guarda la preferencia.** La aplicación no envía ni programa notificaciones.
- **Los cursos agrupan videos y nada más.** No llevan seguimiento de avance, no tienen cuestionarios ni entregan certificados.
- **Al eliminar la cuenta se borra la referencia a la foto**, pero el archivo de imagen que ya fue copiado a la carpeta privada de la aplicación no se elimina.
- **La pantalla de intereses no deja premarcados los intereses ya guardados**: si vuelves a entrar, parte sin selección.
- **Tres de las cinco duraciones de video no se pudieron confirmar en la fuente.** En esos casos la aplicación las identifica como "Duración no verificada" en vez de inventar un tiempo.
