package br.com.solarclean.app.ui.telas.servidor

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import br.com.solarclean.app.ui.AppViewModelProvider
import br.com.solarclean.app.ui.componentes.*
import br.com.solarclean.app.ui.theme.Muted
import br.com.solarclean.app.ui.theme.Navy

/** Configuração do endereço da API (útil para trocar entre emulador e celular físico). */
@Composable
fun TelaServidor(viewModel: ServidorViewModel = viewModel(factory = AppViewModelProvider.Factory)) {
    val urlSalva by viewModel.url.collectAsStateWithLifecycle()
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var campo by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(urlSalva) { if (urlSalva.isNotBlank()) campo = urlSalva }

    val valida = viewModel.urlValida(campo)

    Pagina {
        Titulo("Configuração", "Servidor da API", "Endereço do USBWebServer onde está a pasta solarclean.")
        FaixaAviso(estado.resultado)
        CampoTexto(
            campo, { campo = it.trim() }, "Endereço do servidor",
            erro = if (campo.isNotEmpty() && !valida) "Use o formato http://endereço:porta/solarclean/" else null,
            dica = if (valida) "API: ${viewModel.urlDaApi(campo)}" else null,
            teclado = KeyboardType.Uri, acaoTeclado = ImeAction.Done
        )
        BotaoAcao(
            "Salvar e testar conexão",
            { viewModel.salvarETestar(campo) },
            carregando = estado.testando,
            habilitado = valida,
            icone = Icons.Default.Wifi
        )
        TextButton(onClick = viewModel::restaurarPadrao, modifier = Modifier.fillMaxWidth()) {
            Text("Restaurar endereço padrão (emulador)")
        }
        CartaoBranco {
            Text("Qual endereço usar?", color = Navy, fontWeight = FontWeight.Bold)
            Text("• Emulador do Android Studio: http://10.0.2.2:8080/solarclean/", color = Muted, fontSize = 14.sp)
            Text("• Celular no mesmo Wi-Fi do PC: http://IP-DO-PC:8080/solarclean/ (descubra o IP com o comando ipconfig no Windows)", color = Muted, fontSize = 14.sp)
            Text("• No navegador do PC o mesmo site abre em http://localhost:8080/solarclean/", color = Muted, fontSize = 14.sp)
        }
    }
}
