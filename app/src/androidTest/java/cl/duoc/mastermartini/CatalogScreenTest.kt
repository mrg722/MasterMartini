package cl.duoc.mastermartini

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import cl.duoc.mastermartini.ui.screens.catalogo.CatalogScreen
import cl.duoc.mastermartini.ui.theme.MasterMartiniTheme
import org.junit.Rule
import org.junit.Test

/**
 * Compruebo en un dispositivo que el catálogo se dibuje y muestre sus partes
 * principales: el buscador, los filtros y las recetas del recetario.
 */
class CatalogScreenTest {

    @get:Rule
    val reglaCompose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun el_catalogo_muestra_el_buscador_y_los_filtros() {
        reglaCompose.setContent {
            MasterMartiniTheme {
                CatalogScreen()
            }
        }

        reglaCompose.onNodeWithText("Buscar receta o ingrediente").assertIsDisplayed()
        reglaCompose.onNodeWithText("Todas").assertIsDisplayed()
        reglaCompose.onNodeWithText("Favoritas").assertIsDisplayed()
        // "Con video" aparece en el filtro y además en la etiqueta de cada tarjeta,
        // así que me basta con comprobar el primero.
        reglaCompose.onAllNodesWithText("Con video").onFirst().assertIsDisplayed()
    }

    @Test
    fun el_catalogo_muestra_las_recetas_del_catalogo() {
        reglaCompose.setContent {
            MasterMartiniTheme {
                CatalogScreen()
            }
        }

        reglaCompose.onNodeWithText("Recetas del catálogo").assertIsDisplayed()
        reglaCompose.onNodeWithText("Bombón relleno de avellanas").assertIsDisplayed()
    }
}
