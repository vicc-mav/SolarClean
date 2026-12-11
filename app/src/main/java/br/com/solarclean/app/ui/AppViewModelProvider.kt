package br.com.solarclean.app.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.solarclean.app.AppContainer
import br.com.solarclean.app.SolarCleanApplication
import br.com.solarclean.app.ui.telas.agendamentos.AgendamentosViewModel
import br.com.solarclean.app.ui.telas.agendar.AgendarViewModel
import br.com.solarclean.app.ui.telas.conta.AuthViewModel
import br.com.solarclean.app.ui.telas.conta.PerfilViewModel
import br.com.solarclean.app.ui.telas.contato.ContatoViewModel
import br.com.solarclean.app.ui.telas.servicos.ServicosViewModel
import br.com.solarclean.app.ui.telas.servidor.ServidorViewModel

/** Fábrica que entrega a cada ViewModel os repositórios de que ele precisa. */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { AppViewModel(container().authRepository) }
        initializer { ServicosViewModel(container().catalogoRepository) }
        initializer { AuthViewModel(container().authRepository) }
        initializer { PerfilViewModel(container().authRepository) }
        initializer { AgendamentosViewModel(container().agendamentoRepository) }
        initializer { AgendarViewModel(container().agendamentoRepository, container().catalogoRepository) }
        initializer { ContatoViewModel(container().contatoRepository, container().catalogoRepository, container().authRepository) }
        initializer { ServidorViewModel(container().servidorRepository) }
    }
}

private fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as SolarCleanApplication).container
