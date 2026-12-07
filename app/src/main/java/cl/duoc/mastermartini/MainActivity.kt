package cl.duoc.mastermartini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.mastermartini.data.model.TemaApp
import cl.duoc.mastermartini.ui.navigation.MartiniNavGraph
import cl.duoc.mastermartini.ui.theme.MasterMartiniTheme
import cl.duoc.mastermartini.viewmodel.AppViewModel

/**
 * Punto de entrada de la aplicación. Monto el tema y el grafo de navegación.
 *
 * La apariencia la leo desde [AppViewModel]: desde aquí no toco el
 * almacenamiento, solo observo el estado que el ViewModel me entrega.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val modeloApp: AppViewModel = viewModel()
            val estadoApp by modeloApp.estado.collectAsState()
            val oscuroEnElSistema = isSystemInDarkTheme()

            // La preferencia de Ajustes manda; "Según el sistema" delega en Android.
            val modoOscuro = when (estadoApp.tema) {
                TemaApp.SISTEMA -> oscuroEnElSistema
                TemaApp.CLARO -> false
                TemaApp.OSCURO -> true
            }

            MasterMartiniTheme(
                modoOscuro = modoOscuro,
                escalaTexto = estadoApp.tamanoTexto.factor,
                altoContraste = estadoApp.altoContraste
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MartiniNavGraph(modeloApp = modeloApp)
                }
            }
        }
    }
}
