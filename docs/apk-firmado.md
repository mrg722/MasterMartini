# Cómo generar el APK firmado

Guía paso a paso para empaquetar Master Martini como una aplicación lista para instalar y
distribuir.

---

## 1. Qué es cada cosa

**APK** (*Android Package*) es el archivo que contiene la aplicación completa: el código ya
compilado a bytecode de Android, los recursos, las imágenes y el manifiesto. Es lo que Android
instala en un teléfono.

**Firma digital.** Android **no instala ningún APK sin firmar**. La firma no cifra la aplicación:
sirve para dos cosas distintas.

- *Identidad.* Demuestra quién publicó la aplicación.
- *Integridad.* Si alguien modifica un solo byte del APK después de firmarlo, la firma deja de
  calzar y Android se niega a instalarlo.

**KeyStore.** Es un archivo protegido con contraseña donde se guarda la clave con la que se firma.
Dentro tiene un *alias*, que es el nombre de la clave que se usará.

**Por qué importa de verdad.** Android solo acepta una actualización de una aplicación si viene
firmada **con la misma clave** que la versión anterior. Si se pierde el KeyStore o su contraseña,
no hay forma de actualizar esa aplicación: hay que publicarla de nuevo con otro nombre de paquete
y los usuarios tendrían que reinstalarla desde cero. No existe recuperación.

**Debug y release.** El APK de depuración que genera Android Studio para probar viene firmado con
una clave de depuración automática, igual en todas las instalaciones de Android Studio y con una
contraseña pública. Sirve para probar y **no sirve para distribuir**.

---

## 2. Antes de empezar

- Android Studio abierto con el proyecto.
- La aplicación compilando y corriendo bien. Si no corre, no tiene sentido empaquetarla.

---

## 3. Crear el KeyStore y firmar, desde Android Studio

1. Menú **Build** → **Generate Signed App Bundle / APK…**
2. Elegir **APK** y pulsar **Next**.
3. En **Key store path**, pulsar **Create new…**.
4. Llenar el formulario:

   | Campo | Qué poner |
   |---|---|
   | Key store path | Dónde se guardará el archivo `.jks`. **Fuera del repositorio.** |
   | Password / Confirm | La contraseña del KeyStore |
   | Alias | Un nombre para la clave, por ejemplo `mastermartini` |
   | Password / Confirm (de la clave) | La contraseña de la clave |
   | Validity (years) | 25 o más. Si la clave vence, no se puede volver a publicar |
   | First and Last Name, Organization, City, State, Country Code | Los datos del certificado |

5. **Aceptar** y volver a la ventana anterior, que ya queda con la ruta y el alias completados.
6. Marcar **Remember passwords** solo si el computador es de uso personal.
7. **Next**.
8. En **Build Variants** elegir **release**.
9. Marcar las firmas **V1 (Jar Signature)** y **V2 (Full APK Signature)** si la versión de Android
   Studio las ofrece.
10. **Create**. Al terminar, Android Studio muestra un aviso con el enlace **locate** para abrir la
    carpeta del APK.

El archivo queda en:

```
app\release\app-release.apk
```

---

## 4. Instalar el APK firmado y comprobar que funciona

Con el emulador abierto o el teléfono conectado por USB con la depuración activada:

```powershell
adb install -r "app\release\app-release.apk"
```

Si antes estaba instalada la versión de depuración, Android se niega a reemplazarla porque está
firmada con otra clave. En ese caso hay que desinstalarla primero:

```powershell
adb uninstall cl.duoc.mastermartini
```

Después de instalar, abrir la aplicación desde el menú del dispositivo, igual que cualquier otra.
Hay que recorrerla completa: registro, catálogo, una receta, la preparación, un video, los cursos,
el perfil y los ajustes.

Para comprobar que quedó realmente firmada:

```powershell
& "$env:ANDROID_HOME\build-tools\36.0.0\apksigner.bat" verify --print-certs "app\release\app-release.apk"
```

Debe mostrar el certificado con los datos que se escribieron al crear el KeyStore.

---

## 5. Lo que no hay que hacer nunca

- **No subir el `.jks` al repositorio.** Quien lo tenga junto con la contraseña puede firmar
  aplicaciones haciéndose pasar por el autor.
- **No subir las contraseñas** en `build.gradle.kts` ni en `gradle.properties` versionado. Si se
  quiere automatizar la firma, las contraseñas van en el `gradle.properties` del usuario
  (`C:\Users\<usuario>\.gradle\gradle.properties`), que no se versiona.
- **No perder el KeyStore.** Conviene respaldarlo en un lugar aparte del computador.
- **No distribuir el APK de depuración.** Va firmado con la clave de depuración, que es pública.

El `.gitignore` del proyecto ya excluye `app/release/`, así que el APK firmado no se sube por
accidente.

---

## 6. Qué contiene el APK y qué no

Comprobado abriendo el APK generado, que no es más que un archivo comprimido:

**Sí va dentro:** todo el código de la aplicación, incluidas las clases que consumen el servicio
REST (`ApiService`, `RetrofitInstance`, `RecetasRepository`), los recursos, las imágenes y el
manifiesto.

**No va dentro:** las pruebas. Kotest, MockK, JUnit y las clases de prueba no aparecen en ningún
`classes.dex` del APK. Las pruebas unitarias viven en `app/src/test` y las de interfaz en
`app/src/androidTest`, y se ejecutan desde Android Studio o desde Gradle; nunca se empaquetan con
la aplicación. Eso es lo correcto: el usuario final no debe cargar con el código de pruebas.

Para comprobarlo uno mismo:

```powershell
Expand-Archive -Path "app\release\app-release.apk" -DestinationPath "revision_apk" -Force
```

Y revisar que dentro estén `classes*.dex`, `resources.arsc`, `res\` y `AndroidManifest.xml`.

---

## 7. Resumen del flujo

```
Código que compila y corre
            │
            ▼
Build → Generate Signed App Bundle / APK
            │
            ▼
Crear el KeyStore (.jks)  ──►  guardarlo fuera del repositorio y respaldarlo
            │
            ▼
Elegir la variante release y firmar
            │
            ▼
app\release\app-release.apk
            │
            ▼
adb install -r  ──►  recorrer la app completa en el dispositivo
```
