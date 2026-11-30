package cl.duoc.mastermartini.data.repository

import android.content.Context
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Me encargo de los archivos de la foto de perfil: los creo, copio la imagen
 * elegida en la galería y entrego la referencia que Android puede compartir.
 *
 * Existo para que el ViewModel no tenga que saber de carpetas, de `File` ni de
 * `FileProvider`: él solo me pide una foto y yo le devuelvo una [Uri].
 */
class FotoPerfilRepository(contexto: Context) {

    private val contexto = contexto.applicationContext

    /**
     * Preparo un archivo vacío donde la cámara podrá dejar la foto y devuelvo su
     * [Uri]. Devuelvo `null` si no se pudo crear la carpeta de destino.
     */
    fun prepararDestinoDeCaptura(): DestinoFoto? {
        val archivo = crearArchivoVacio() ?: return null
        return DestinoFoto(archivo = archivo, uri = uriDe(archivo))
    }

    /** Convierto un archivo ya existente en la [Uri] que la app puede compartir. */
    fun uriDe(archivo: File): Uri =
        FileProvider.getUriForFile(contexto, "${contexto.packageName}.fileprovider", archivo)

    /**
     * Copio dentro de la app la imagen que la persona eligió en la galería y
     * devuelvo la [Uri] de la copia, para no depender de un permiso temporal.
     */
    suspend fun copiarDesdeGaleria(origen: Uri): Uri = withContext(Dispatchers.IO) {
        val destino = crearArchivoVacio() ?: throw IOException("No se pudo crear el archivo de destino")
        contexto.contentResolver.openInputStream(origen)?.use { entrada ->
            destino.outputStream().use { salida -> entrada.copyTo(salida) }
        } ?: throw IOException("No se pudo leer la imagen elegida")
        uriDe(destino)
    }

    /** Borro un archivo de captura que al final no se usó. */
    fun descartar(archivo: File?) {
        archivo?.delete()
    }

    private fun crearArchivoVacio(): File? {
        val directorio = contexto.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: return null
        if (!directorio.exists() && !directorio.mkdirs()) return null
        return File(directorio, "perfil_${System.currentTimeMillis()}.jpg")
    }

    /** Junto el archivo y su [Uri] para que la pantalla pueda lanzar la cámara y luego confirmar. */
    data class DestinoFoto(val archivo: File, val uri: Uri)
}
