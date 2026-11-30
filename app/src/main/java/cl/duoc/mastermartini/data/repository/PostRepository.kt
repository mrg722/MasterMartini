package cl.duoc.mastermartini.data.repository

import cl.duoc.mastermartini.data.model.Post
import cl.duoc.mastermartini.data.remote.ApiService
import cl.duoc.mastermartini.data.remote.RetrofitInstance

/**
 * Traigo las publicaciones desde la API REST externa.
 *
 * Soy el único que sabe que los datos vienen por red: el ViewModel me pide la
 * lista y no se entera de Retrofit. Recibo el servicio por parámetro para poder
 * reemplazarlo por uno falso en las pruebas.
 */
open class PostRepository(private val api: ApiService = RetrofitInstance.api) {

    /** Pido las publicaciones a la API. Dejo que el error suba para que el ViewModel lo muestre. */
    open suspend fun getPosts(): List<Post> = api.getPosts()
}
