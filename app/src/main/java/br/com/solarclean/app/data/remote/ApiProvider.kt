package br.com.solarclean.app.data.remote

import br.com.solarclean.app.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cria o Retrofit a partir do endereço do servidor salvo nas configurações.
 * Se o usuário trocar o endereço (ex.: emulador -> celular), um novo Retrofit é criado.
 */
class ApiProvider {

    private val cliente: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor(
            // Mostra as requisições no Logcat (filtro "okhttp") apenas na versão de depuração
            HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
                else HttpLoggingInterceptor.Level.NONE
            }
        )
        .build()

    private var urlAtual: String? = null
    private var apiAtual: SolarCleanApi? = null

    @Synchronized
    fun api(urlServidor: String): SolarCleanApi {
        val urlApi = montarUrlApi(urlServidor)
        val existente = apiAtual
        if (existente != null && urlApi == urlAtual) return existente

        val nova = Retrofit.Builder()
            .baseUrl(urlApi) // lança IllegalArgumentException se o endereço for inválido
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SolarCleanApi::class.java)
        apiAtual = nova
        urlAtual = urlApi
        return nova
    }

    companion object {
        /** "http://10.0.2.2:8080/solarclean" -> "http://10.0.2.2:8080/solarclean/api/mobile/" */
        fun montarUrlApi(urlServidor: String): String =
            urlServidor.trim().trimEnd('/') + "/api/mobile/"
    }
}
