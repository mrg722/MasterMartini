package cl.duoc.mastermartini

import cl.duoc.mastermartini.data.model.PerfilUsuario
import cl.duoc.mastermartini.data.validation.ValidadorPerfil
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Compruebo las validaciones de los datos del negocio: el teléfono, la
 * dirección y sobre todo el RUT de la empresa, que lleva cálculo de verdad.
 */
class ValidacionNegocioTest : StringSpec({

    "acepto un RUT con digito verificador correcto" {
        // 76192083-9 es un RUT sintetico cuyo digito verificador calza.
        ValidadorPerfil.validarRut("76192083-9") shouldBe null
    }

    "acepto el mismo RUT escrito con puntos" {
        ValidadorPerfil.validarRut("76.192.083-9") shouldBe null
    }

    "acepto un RUT terminado en K" {
        ValidadorPerfil.validarRut("16043371-K") shouldBe null
    }

    "rechazo un RUT con el digito verificador cambiado" {
        ValidadorPerfil.validarRut("76192083-8") shouldNotBe null
    }

    "rechazo un RUT demasiado corto" {
        ValidadorPerfil.validarRut("123-4") shouldNotBe null
    }

    "rechazo un RUT vacio" {
        ValidadorPerfil.validarRut("") shouldNotBe null
    }

    "rechazo un RUT con letras en el cuerpo" {
        ValidadorPerfil.validarRut("7A192083-9") shouldNotBe null
    }

    "acepto un telefono chileno de nueve digitos" {
        ValidadorPerfil.validarTelefono("912345678") shouldBe null
    }

    "acepto el telefono escrito con espacios y mas" {
        ValidadorPerfil.validarTelefono("+56 9 1234 5678") shouldBe null
    }

    "rechazo un telefono demasiado corto" {
        ValidadorPerfil.validarTelefono("1234") shouldNotBe null
    }

    "rechazo una direccion de dos letras" {
        ValidadorPerfil.validarDireccion("Av") shouldNotBe null
    }

    "exijo elegir rubro y tamano del negocio" {
        ValidadorPerfil.validarTipoNegocio("") shouldNotBe null
        ValidadorPerfil.validarTamanoNegocio("") shouldNotBe null
        ValidadorPerfil.validarTipoNegocio("pasteleria") shouldBe null
        ValidadorPerfil.validarTamanoNegocio("pequeno") shouldBe null
    }

    "un perfil completo de negocio pasa todas las validaciones" {
        val perfil = PerfilUsuario(
            nombre = "Martin Reyes",
            correo = "martin@example.com",
            telefono = "+56 9 1234 5678",
            direccion = "Avenida Siempre Viva 742, Santiago",
            rutEmpresa = "76192083-9",
            tipoNegocio = "pasteleria",
            tamanoNegocio = "pequeno",
            fechaNacimiento = "15/03/1968",
            preferenciasAlimentarias = "Sin restricciones"
        )

        ValidadorPerfil.validar(perfil).esValido shouldBe true
    }

    "un perfil sin datos de negocio no pasa" {
        val perfil = PerfilUsuario(
            nombre = "Martin Reyes",
            correo = "martin@example.com",
            fechaNacimiento = "15/03/1968"
        )

        ValidadorPerfil.validar(perfil).esValido shouldBe false
    }
})
