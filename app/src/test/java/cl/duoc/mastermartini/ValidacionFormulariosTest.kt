package cl.duoc.mastermartini

import cl.duoc.mastermartini.data.model.PerfilUsuario
import cl.duoc.mastermartini.data.validation.ValidadorRegistro
import cl.duoc.mastermartini.data.validation.ValidadorPerfil
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

/**
 * Compruebo las reglas de validación del registro y del perfil sin levantar la
 * aplicación: trabajo directo contra los validadores.
 */
class ValidacionFormulariosTest {

    /** Verifico que un formulario en blanco reclame los cinco campos a la vez. */
    @Test
    fun registroVacioMuestraTodosLosErrores() {
        val errores = ValidadorRegistro.validarFormulario("", "", "", "", false)
        assertFalse(errores.esValido)
        assertNotNull(errores.errorNombre)
        assertNotNull(errores.errorCorreo)
        assertNotNull(errores.errorContrasena)
        assertNotNull(errores.errorConfirmacion)
        assertNotNull(errores.errorTerminos)
    }

    /** Verifico que un registro bien llenado pase sin errores. */
    @Test
    fun registroValidoAceptaDatosDePrueba() {
        assertTrue(ValidadorRegistro.validarFormulario("Persona de prueba", "prueba@example.com", "clave1", "clave1", true).esValido)
    }

    /** Reviso que se rechacen correos mal formados, contraseñas cortas y términos sin aceptar. */
    @Test
    fun rechazaCorreoIncorrectoYConfirmacionDistinta() {
        listOf("sin-arroba", "a..b@example.com", "a@-dominio.com", "a@dominio").forEach {
            assertNotNull(ValidadorRegistro.validarCorreo(it))
        }
        assertNotNull(ValidadorRegistro.validarConfirmacion("clave1", "clave2"))
        assertNotNull(ValidadorRegistro.validarContrasena("12345"))
        assertNotNull(ValidadorRegistro.validarTerminos(false))
    }

    /** Confirmo que el validador del perfil reutiliza las reglas de nombre y correo del registro. */
    @Test
    fun perfilReutilizaValidacionesDeNombreYCorreo() {
        val errores = ValidadorPerfil.validar(PerfilUsuario())
        assertNotNull(errores.nombre)
        assertNotNull(errores.correo)
        assertNotNull(errores.fechaNacimiento)
    }

    /** Pruebo días que no existen, meses inválidos, fechas futuras y formatos distintos a dd/mm/aaaa. */
    @Test
    fun fechaRechazaDiasImposiblesYFuturo() {
        val hoy = LocalDate.of(2026, 10, 26)
        listOf("31/04/2000", "29/02/2001", "01/13/2000", "27/10/2026", "01/01/0000", "2000-01-01", "").forEach {
            assertNotNull(it, ValidadorPerfil.validarFecha(it, hoy))
        }
        assertNull(ValidadorPerfil.validarFecha("29/02/2000", hoy))
        assertNull(ValidadorPerfil.validarFecha("26/10/2026", hoy))
    }

    /** Verifico que las preferencias acepten cualquier texto y solo rechacen el vacío. */
    @Test
    fun perfilValidoAceptaPreferenciasLibres() {
        val perfil = PerfilUsuario(
            nombre = "Persona de prueba",
            correo = "prueba@example.com",
            telefono = "912345678",
            direccion = "Avenida de prueba 123",
            rutEmpresa = "76192083-9",
            tipoNegocio = "pasteleria",
            tamanoNegocio = "pequeno",
            fechaNacimiento = "15/03/1968",
            preferenciasAlimentarias = "Sin restricciones"
        )
        assertTrue(ValidadorPerfil.validar(perfil).esValido)
        assertNull(ValidadorPerfil.validarPreferencias("Preferencia de prueba"))
        assertNotNull(ValidadorPerfil.validarPreferencias("   "))
    }
}
