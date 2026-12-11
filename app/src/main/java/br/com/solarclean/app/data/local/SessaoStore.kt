package br.com.solarclean.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import br.com.solarclean.app.BuildConfig
import br.com.solarclean.app.data.remote.UsuarioDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.io.IOException

/** Arquivo de preferências do app (fica em /data/data/br.com.solarclean.app/files/datastore). */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "solarclean")

/** Usuário logado no aparelho. */
data class Sessao(
    val token: String,
    val usuarioId: Int,
    val nome: String,
    val email: String
) {
    val primeiroNome: String get() = nome.trim().substringBefore(' ')
}

/**
 * Persistência LOCAL do aplicativo (Jetpack DataStore):
 *  - token e dados básicos do usuário logado (o login continua após fechar o app);
 *  - endereço do servidor da API (emulador ou celular na rede local);
 *  - cópia do catálogo de serviços (cache para abrir os preços sem conexão).
 * Os agendamentos, contas e mensagens ficam no MySQL, através da API.
 */
class SessaoStore(private val context: Context) {

    private object Chaves {
        val TOKEN = stringPreferencesKey("token")
        val USUARIO_ID = intPreferencesKey("usuario_id")
        val NOME = stringPreferencesKey("usuario_nome")
        val EMAIL = stringPreferencesKey("usuario_email")
        val URL_SERVIDOR = stringPreferencesKey("url_servidor")
        val CACHE_CATALOGO = stringPreferencesKey("cache_catalogo")
    }

    private val preferencias: Flow<Preferences> = context.dataStore.data
        .catch { erro -> if (erro is IOException) emit(emptyPreferences()) else throw erro }

    val sessao: Flow<Sessao?> = preferencias.map { p ->
        val token = p[Chaves.TOKEN]
        if (token.isNullOrBlank()) null
        else Sessao(token, p[Chaves.USUARIO_ID] ?: 0, p[Chaves.NOME].orEmpty(), p[Chaves.EMAIL].orEmpty())
    }

    val urlServidor: Flow<String> = preferencias.map { it[Chaves.URL_SERVIDOR] ?: BuildConfig.API_URL_PADRAO }

    suspend fun sessaoAtual(): Sessao? = sessao.first()

    suspend fun urlServidorAtual(): String = urlServidor.first()

    suspend fun salvarSessao(token: String, usuario: UsuarioDto) {
        context.dataStore.edit {
            it[Chaves.TOKEN] = token
            it[Chaves.USUARIO_ID] = usuario.id
            it[Chaves.NOME] = usuario.nome
            it[Chaves.EMAIL] = usuario.email
        }
    }

    suspend fun atualizarNome(nome: String) {
        context.dataStore.edit { it[Chaves.NOME] = nome }
    }

    suspend fun encerrarSessao() {
        context.dataStore.edit {
            it.remove(Chaves.TOKEN)
            it.remove(Chaves.USUARIO_ID)
            it.remove(Chaves.NOME)
            it.remove(Chaves.EMAIL)
        }
    }

    suspend fun salvarUrlServidor(url: String) {
        context.dataStore.edit { it[Chaves.URL_SERVIDOR] = url.trim() }
    }

    suspend fun restaurarUrlPadrao() {
        context.dataStore.edit { it.remove(Chaves.URL_SERVIDOR) }
    }

    suspend fun lerCacheCatalogo(): String? = preferencias.first()[Chaves.CACHE_CATALOGO]

    suspend fun salvarCacheCatalogo(json: String) {
        context.dataStore.edit { it[Chaves.CACHE_CATALOGO] = json }
    }
}
