# Guion de presentación — Defensa Evaluación 3

**Asignatura:** DSY1105 — Desarrollo de Aplicaciones Móviles (Duoc UC)
**Estudiante:** Martín Reyes
**Proyecto:** Master Martini — recetario de cocina chilena con video en cada preparación
**Stack:** Kotlin, Jetpack Compose, Material 3, microservicio propio en Spring Boot

> Regla de oro de esta defensa: si la app no se ejecuta, los ítems siguientes no se evalúan. Primero que corra, después hablamos.

---

## 1. Tabla de tiempos (15 minutos)

| # | Sección | Tiempo | Acumulado |
|---|---|---|---|
| 0 | Presentación del proyecto y app abierta en pantalla | 0:45 | 0:45 |
| 1 | Diseño visual con Material 3 | 1:00 | 1:45 |
| 2 | Formularios validados | 1:30 | 3:15 |
| 3 | Navegación fluida | 1:00 | 4:15 |
| 4 | Gestión de estado | 1:30 | 5:45 |
| 5 | Almacenamiento local | 1:15 | 7:00 |
| 6 | Consumo de APIs externas | 1:45 | 8:45 |
| 7 | Conexión con microservicio Spring Boot | 1:45 | 10:30 |
| 8 | Pruebas unitarias | 1:15 | 11:45 |
| 9 | APK firmado | 0:45 | 12:30 |
| 10 | Documentación técnica | 0:45 | 13:15 |
| — | Limitaciones declaradas + preguntas | 1:45 | 15:00 |

Si el tiempo se acorta, los que se recortan son 9 y 10 (se muestran con documentos, no con demo). Los que **no** se recortan son 6 y 7.

---

## 2. Antes de empezar (checklist previa)

Hacer esto **antes** de que el profesor se siente al lado, en este orden:

1. **Reiniciar el emulador.** Después de varias reinstalaciones pierde el renderizado y queda en blanco. Reiniciarlo lo arregla. Hacerlo siempre, aunque ahora se vea bien.
2. **Levantar el microservicio.** En la carpeta `servidor/`:
   ```
   gradlew.bat bootRun
   ```
   Esperar a que termine de arrancar. No cerrar esa consola durante la defensa.
3. **Abrir el puerto hacia el emulador.** En este computador el cortafuegos bloquea `10.0.2.2`, así que:
   ```
   adb reverse tcp:8080 tcp:8080
   ```
   Si no se corre esto, el catálogo se va a la copia local y se pierde el demostrable 7.
4. **Instalar y abrir la app una vez completa**, antes de la defensa: catálogo, detalle con video, perfil, favoritas. Confirmar que bajo el título del catálogo dice **"actualizado desde el servidor"**.
5. **Dejar abierto en Android Studio**, en pestañas, para no buscar en vivo:
   - `ValidadorRegistro.kt`
   - el archivo del grafo de navegación
   - un ViewModel con `SavedStateHandle`
   - el repositorio de recetas (el que tiene el respaldo local)
   - un archivo de pruebas
6. **Dejar abierto en el navegador o explorador de archivos:** `docs/arquitectura.md`, `docs/apk-firmado.md` y el manual en PDF.

Si algo de esto falla, decirlo de frente y arreglarlo antes de seguir. Mejor 40 segundos arreglando que todo el resto de la rúbrica caído.

---

## 3. Los 10 demostrables

### 3.1 Diseño visual funcional con Material 3

**En pantalla:**
Abrir la app en el catálogo. Hacer scroll por las tarjetas. Entrar a Ajustes y cambiar el tema claro/oscuro. Volver al catálogo para que se vea el cambio de colores aplicado.

**Qué decir:**
> "La interfaz completa está en Jetpack Compose con Material 3. Son 23 archivos que usan componentes de Material 3, y tengo cuatro esquemas de color definidos, con su versión clara y oscura."

> "Los componentes que repito —tarjetas de receta, campos de formulario, barras— los tengo en `ui/components` como componentes reutilizables propios, para no duplicar estilo en cada pantalla."

**Si pide código:** `ui/theme/` (archivo de esquemas de color) y `ui/components/`.

---

### 3.2 Formularios validados

**En pantalla:**
Ir a Registro. Hacer esto a propósito, en este orden:
1. Nombre "ab" → sale el error de mínimo 3 caracteres.
2. Correo "martin@" → error de formato.
3. Contraseña "123" → error de mínimo 6.
4. Confirmación distinta → error de confirmación.
5. Dejar los términos sin marcar → error de términos.
6. Ir a Perfil y poner fecha "31/02/2025" y después una fecha futura → error en los dos casos.
7. Completar todo bien y recién entonces el botón deja continuar.

**Qué decir:**
> "Las validaciones no están dentro de la pantalla: están en dos clases, `ValidadorRegistro` y `ValidadorPerfil`, con nueve funciones en total. La pantalla solo muestra el mensaje que devuelve el validador."

> "Las reglas son: nombre mínimo 3 caracteres, correo con expresión regular, contraseña mínimo 6, confirmación idéntica, términos obligatorios y fecha en formato dd/mm/aaaa estricto, que además no puede ser futura. El 31 de febrero lo rechaza porque la validación de fecha es estricta, no solo de formato."

**Si pide código:** `ValidadorRegistro.kt` y `ValidadorPerfil.kt`. Son los mismos archivos que cubren las pruebas unitarias, así que conviene mencionarlo acá para el demostrable 8.

---

### 3.3 Navegación fluida

**En pantalla:**
Catálogo → detalle de una receta → atrás → favoritas → perfil → intereses → atrás. Que se vean las transiciones animadas al entrar y salir de detalle.

**Qué decir:**
> "Uso Navigation Compose. El grafo tiene 13 rutas y 13 destinos, con cuatro transiciones animadas."

> "Una decisión que tomé: el grafo solo navega, no toca datos. No hay lógica de negocio ni acceso a repositorios en el grafo; solo declara rutas y pasa argumentos. Eso lo deja legible y hace que cambiar una pantalla no obligue a tocar la navegación."

**Si pide código:** el archivo del grafo de navegación. Mostrar una ruta con argumento (por ejemplo el id de receta) y decir que el ViewModel lo lee con `SavedStateHandle`; eso conecta directo con el punto siguiente.

---

### 3.4 Gestión de estado

**En pantalla:**
En el catálogo, escribir en el buscador y mostrar cómo la lista reacciona. Marcar una receta como favorita, volver atrás, entrar de nuevo: sigue marcada. Rotar el emulador si el profesor lo pide: el estado se mantiene.

**Qué decir:**
> "Hay 13 ViewModels. Todos exponen el estado como un `StateFlow` de una data class de estado, no variables sueltas. La pantalla observa ese flujo y se redibuja sola."

> "Los ViewModels que dependen de un argumento de la ruta, como el detalle de receta, leen ese argumento con `SavedStateHandle`. Así el ViewModel no depende de que la pantalla le pase el id a mano."

> "La arquitectura es MVVM estricta: UI → ViewModel → Repository → modelos y fuentes de datos. La UI no sabe de dónde viene el dato."

**Si pide código:** el ViewModel del detalle de receta (tiene `StateFlow`, data class de estado y `SavedStateHandle` en un solo archivo).

**Si pide demostrar que MVVM es real:** usar búsqueda de texto en el proyecto en vivo. Tres búsquedas:
- en `data/` y `viewmodel/`, buscar importaciones de `ui` → no hay resultados
- en `data/`, buscar `androidx.compose` → no hay resultados
- en `ui/`, buscar `DataStore` y los repositorios → no hay resultados

> "Eso es la prueba: las capas de abajo no conocen a las de arriba, y la UI no conoce ni el almacenamiento ni los repositorios."

---

### 3.5 Almacenamiento local

**En pantalla:**
Cambiar el tema a oscuro. Marcar una favorita. Editar el nombre en el perfil. **Cerrar la app por completo** (recientes → cerrar) y volver a abrirla. Todo quedó guardado.

**Qué decir:**
> "El almacenamiento local es Preferences DataStore. Tengo 14 claves definidas, que cubren los datos de cuenta, el perfil, los intereses, las favoritas, el tema, las notificaciones y la sesión."

> "La UI no habla con DataStore directamente. Pasa por el repositorio. Por eso cuando mostré que `ui/` no importa DataStore, eso no era casualidad, era la regla."

**Si pide código:** el archivo donde están declaradas las claves de DataStore, y el repositorio que las usa.

---

### 3.6 Consumo de APIs externas

**En pantalla:**
1. Abrir el buscador por código de barras y consultar un producto → se muestra el resultado de Open Food Facts en español.
2. Abrir la sección de recetario internacional → se cargan recetas de TheMealDB y aparecen en español.

**Qué decir:**
> "Consumo dos APIs de terceros, con propósitos distintos. Open Food Facts me devuelve un producto a partir de su código de barras, y ya viene en español. TheMealDB me da un recetario internacional, pero viene en inglés."

> "Para eso agregué un tercer servicio, MyMemory, que traduce al español el contenido de las recetas internacionales antes de mostrarlas. Es una traducción automática del servicio, no una traducción escrita por mí, y por eso a veces los nombres de ingredientes quedan raros."

**Si pide código:** la interfaz Retrofit de cada API y el repositorio que orquesta "traer de TheMealDB y pasar por MyMemory".

---

### 3.7 Conexión con microservicio en Spring Boot

Este es el ítem que más cuesta y el que más se nota. No improvisar.

**En pantalla:**
1. Mostrar primero la consola donde está corriendo `bootRun`, para que se vea que el servicio es propio y está arriba.
2. En el navegador, abrir `http://localhost:8080/api/estado` → responde.
3. Abrir `http://localhost:8080/api/recetas?buscar=pastel` → devuelve filtrado.
4. Repetir la búsqueda sin tildes (por ejemplo "limon" en lugar de "limón") → devuelve igual.
5. Abrir `http://localhost:8080/api/recetas/9999` → devuelve 404.
6. Volver a la app, al catálogo, y apuntar el texto bajo el título: **"actualizado desde el servidor"**.

**Qué decir:**
> "El microservicio lo hice yo. Es Spring Boot 3.5.16 sobre Java 21 y está en la carpeta `servidor/` del mismo repositorio."

> "Tiene tres endpoints: `/api/estado` para verificar que está vivo, `/api/recetas` con un parámetro `buscar` que filtra en el servidor sin distinguir tildes, y `/api/recetas/{id}`, que devuelve 404 si el id no existe."

> "El filtrado por tildes lo hago en el servidor, no en la app, para que el cliente no tenga que normalizar texto."

> "La app lo consume con Retrofit. Cuando el servicio responde, el catálogo muestra 'actualizado desde el servidor' bajo el título: ese texto es la señal de que la conexión está activa."

> "Si el servicio no responde, la app usa una copia local de las recetas. El catálogo nunca queda vacío."

**Si pide código:** el controlador en `servidor/` (los tres endpoints en un archivo) y, en la app, la interfaz Retrofit del microservicio más el repositorio que decide servidor o copia local.

**Si no aparece "actualizado desde el servidor":** no insistir en la app. Revisar en voz alta, rápido: ¿la consola de `bootRun` sigue arriba?, ¿se corrió `adb reverse tcp:8080 tcp:8080`? Decirlo:
> "El cortafuegos de este equipo bloquea la ruta 10.0.2.2, así que redirijo el puerto con adb reverse. Lo corro de nuevo."

---

### 3.8 Pruebas unitarias

**En pantalla:**
Ejecutar las pruebas desde Android Studio y mostrar el resultado en verde. Si demora mucho, mostrar la ejecución ya hecha y abrir un archivo de pruebas.

**Qué decir:**
> "Para la lógica uso Kotest sobre JUnit 5, con MockK para dobles de prueba y kotlinx-coroutines-test para las corrutinas. Para la interfaz uso Compose UI Test."

> "Son cuatro archivos de pruebas unitarias y uno de interfaz: 19 pruebas unitarias y 2 de interfaz, todas pasando."

> "Lo que está cubierto es la lógica de validación y la de repositorio, que es donde un error se paga caro. La interfaz tiene dos pruebas puntuales, no cobertura completa."

**Si pide código:** uno de los archivos de pruebas de validaciones. Mostrar una prueba que verifique el rechazo de fecha futura: es corta y se entiende sola.

---

### 3.9 Generación de APK firmado

**En pantalla:**
Abrir `docs/apk-firmado.md` y mostrar el APK generado en el explorador de archivos.

**Qué decir:**
> "El APK está firmado con un KeyStore propio, no con la firma de depuración. El procedimiento completo —generación del KeyStore, configuración de la variante de release y la ruta del APK resultante— está documentado en `docs/apk-firmado.md`."

> "El KeyStore y sus contraseñas no están en el repositorio."

**Si pide código:** `app/build.gradle.kts`, la sección de firma de la variante release.

---

### 3.10 Documentación técnica del proyecto

**En pantalla:**
Abrir en este orden: `README`, `docs/arquitectura.md`, el manual de uso en PDF (con capturas reales), `docs/apk-firmado.md`.

**Qué decir:**
> "La documentación son cuatro piezas. El README para instalar y ejecutar, incluido cómo levantar el microservicio. `docs/arquitectura.md` con las capas y las decisiones de diseño. El manual de uso, que está en markdown, en Word y en PDF, con capturas reales de la app. Y `docs/apk-firmado.md` con el procedimiento de firma."

> "El manual está en los tres formatos porque el markdown es el que mantengo, y el Word y el PDF son para entregar."

---

## 4. Preguntas probables y cómo responderlas

**1. ¿Por qué MVVM y cómo me lo demuestras?**
> "Porque separa qué se muestra de cómo se obtiene, y eso me permite probar la lógica sin levantar la interfaz. Se lo demuestro con búsquedas de texto: `data/` y `viewmodel/` no importan nada de `ui/`, `data/` no importa Compose, y la UI no conoce DataStore ni los repositorios. Si alguna de esas búsquedas diera resultados, la arquitectura estaría roto en ese punto."

**2. ¿Qué pasa si el servidor no está corriendo?**
> "La app usa una copia local de las recetas y el catálogo sigue funcionando; lo que no aparece es el texto 'actualizado desde el servidor'. Lo hice así a propósito: preferí que el catálogo nunca quede vacío antes que mostrar un error en pantalla."

**3. ¿Por qué dos APIs de terceros y además un microservicio propio? ¿No es redundante?**
> "No, porque hacen cosas distintas. Open Food Facts resuelve productos por código de barras, que yo no podría generar. TheMealDB aporta recetario internacional. Y el microservicio sirve mis propias recetas chilenas, que no existen en ninguna API pública, y además me permite hacer el filtrado en el servidor. Las de terceros me dan datos que no tengo; el propio me da control sobre mis datos."

**4. ¿Por qué las recetas internacionales están en inglés y cómo las traduces?**
> "TheMealDB publica su contenido en inglés, no tiene versión en español. Las paso por MyMemory, un servicio de traducción, antes de mostrarlas. Es traducción automática del servicio, así que la calidad depende de él: en ingredientes puntuales queda imprecisa. No la corrijo a mano."

**5. ¿Qué probaste y qué no?**
> "Probé la lógica de validación y la de repositorio: 19 pruebas unitarias. De interfaz tengo 2 pruebas con Compose UI Test, puntuales. No tengo cobertura completa de la interfaz, ni pruebas de integración contra el microservicio real. Prioricé donde un error es silencioso: si una validación falla, nadie se da cuenta hasta que se guardan datos malos."

**6. ¿Por qué las pruebas no van en el APK?**
> "Porque están en los directorios de prueba, que Gradle compila en sus propias variantes, no en la de release. El APK no lleva ni las pruebas ni sus dependencias, como Kotest o MockK. Eso mantiene el APK más liviano y no deja código de prueba en el producto."

**7. ¿Qué es el KeyStore y qué pasa si lo pierdes?**
> "Es el archivo que contiene la clave privada con la que se firma el APK. Android usa esa firma para verificar que una actualización viene del mismo autor. Si lo pierdo, no puedo volver a publicar una actualización de esa misma aplicación: tendría que publicarla como una app nueva, con otro identificador, y los usuarios que ya la tuvieran no recibirían la actualización. Por eso se guarda fuera del repositorio y respaldado."

**8. ¿Por qué el filtrado por tildes está en el servidor y no en la app?**
> "Porque si lo pongo en la app, cada cliente tiene que implementar la misma normalización. En el servidor lo hago una vez y cualquier cliente que consuma el endpoint recibe el mismo comportamiento."

**9. ¿Por qué Preferences DataStore y no Room o SharedPreferences?**
> "Lo que guardo son 14 claves de preferencias y datos simples: perfil, tema, favoritas, sesión. No hay consultas relacionales, así que Room sería más maquinaria de la que necesito. Y DataStore sobre SharedPreferences porque es asíncrono y expone flujos, que es lo que ya uso en los ViewModels."

**10. Modifica algo en vivo: cambia el mínimo de la contraseña de 6 a 8.**
> "Está en `ValidadorRegistro`, en una sola función."
Abrir el archivo, cambiar el número, ejecutar la pantalla de registro y mostrar que ahora rechaza una contraseña de 7 caracteres. Mencionar:
> "Si el cambio de regla rompe una prueba unitaria, la prueba lo va a avisar, porque hay pruebas sobre ese validador."

**11. ¿Dónde está el estado cuando rotas la pantalla?**
> "En el ViewModel, que sobrevive al cambio de configuración. Y el argumento de ruta lo recupero con `SavedStateHandle`, así que el detalle de receta se vuelve a construir con el mismo id."

**12. ¿El grafo de navegación hace algo más que navegar?**
> "No, y es deliberado. Solo declara las 13 rutas y pasa argumentos. No lee ni escribe datos. Si tuviera lógica ahí, cualquier cambio de pantalla me obligaría a tocar la navegación."

---

## 5. Limitaciones que conviene declarar antes de que las pregunten

Decirlas en bloque, al final de la demo, antes de las preguntas. Suena mejor declarado que descubierto.

> "Antes de las preguntas, quiero dejar claro qué está hecho y qué no, para no vender más de lo que hay."

1. **Cuenta y sesión son locales.** No hay backend de autenticación. El registro y el inicio de sesión se validan y se guardan en el dispositivo; no hay servidor de usuarios ni contraseñas en servidor.
2. **El interruptor de notificaciones solo guarda la preferencia.** No hay envío ni programación de notificaciones detrás.
3. **Los cursos no llevan seguimiento de avance.** Se pueden ver, pero no se registra en qué parte quedó el usuario.
4. **Al eliminar la cuenta no se borra el archivo físico de la foto.** Se limpian los datos guardados, pero la imagen queda en el almacenamiento del dispositivo.
5. **La pantalla de intereses no deja premarcados los intereses ya guardados.** Se guardan bien, pero al volver a entrar la pantalla parte en blanco.
6. **El microservicio guarda las recetas en memoria, sin base de datos.** Si se reinicia el servicio, vuelve a su conjunto inicial. Suficiente para esta entrega, insuficiente para producción.
7. **Tres de las cinco duraciones de video no se pudieron confirmar en la fuente.** Están declaradas, pero no verificadas contra el video original.

Si el profesor pregunta "¿y por qué no lo hiciste?", la respuesta honesta sirve:
> "Prioricé que los diez demostrables estuvieran completos y funcionando antes que agregar alcance. Esas siete están identificadas y sé exactamente dónde se arreglan."

---

## 6. Cierre (20 segundos)

> "Resumiendo: interfaz en Compose con Material 3, validaciones separadas y probadas, navegación que solo navega, estado en 13 ViewModels con StateFlow, persistencia en DataStore, dos APIs de terceros más un servicio de traducción, y un microservicio propio en Spring Boot con tres endpoints que la app consume con respaldo local. 19 pruebas unitarias y 2 de interfaz pasando, APK firmado y documentación en el repositorio."
