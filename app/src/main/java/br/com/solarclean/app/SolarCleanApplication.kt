package br.com.solarclean.app

import android.app.Application
import br.com.solarclean.app.dispositivo.Notificacoes

/** Primeira classe criada quando o app abre: monta as dependências e o canal de notificação. */
class SolarCleanApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        Notificacoes.criarCanal(this)
    }
}
