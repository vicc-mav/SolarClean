package br.com.solarclean.app.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.solarclean.app.ui.theme.*

/** Container padrão das telas: rolagem vertical e espaçamento consistente. */
@Composable
fun Pagina(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        content = content
    )
}

/** Título de seção. O "heading()" permite ao TalkBack pular de título em título. */
@Composable
fun Titulo(kicker: String? = null, titulo: String, subtitulo: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (kicker != null) {
            Text(kicker.uppercase(), color = Blue, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        }
        Text(
            titulo,
            modifier = Modifier.semantics { heading() },
            color = Navy, fontSize = 26.sp, lineHeight = 31.sp, fontWeight = FontWeight.ExtraBold
        )
        if (subtitulo != null) Text(subtitulo, color = Muted, fontSize = 15.sp, lineHeight = 22.sp)
    }
}

/** Botão principal. Enquanto [carregando], mostra um indicador e não aceita novo toque. */
@Composable
fun BotaoAcao(
    texto: String,
    onClick: () -> Unit,
    secundario: Boolean = false,
    carregando: Boolean = false,
    habilitado: Boolean = true,
    icone: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = habilitado && !carregando,
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (secundario) Navy else Yellow,
            contentColor = if (secundario) Color.White else Navy
        )
    ) {
        if (carregando) {
            CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = if (secundario) Color.White else Navy)
            Spacer(Modifier.width(10.dp))
            Text("Aguarde...", fontWeight = FontWeight.Bold)
        } else {
            if (icone != null) {
                Icon(icone, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(texto, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun CartaoInfo(
    titulo: String,
    corpo: String,
    icone: ImageVector = Icons.Default.CheckCircle,
    destaque: String? = null
) {
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).background(YellowSoft, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icone, contentDescription = null, tint = Blue)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, color = Navy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(corpo, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
            }
            if (destaque != null) {
                Spacer(Modifier.width(8.dp))
                Text(destaque, color = Blue, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun CartaoBranco(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
    }
}

/** Campo de texto com mensagem de erro logo abaixo (prevenção e recuperação de erros). */
@Composable
fun CampoTexto(
    valor: String,
    onChange: (String) -> Unit,
    rotulo: String,
    erro: String? = null,
    dica: String? = null,
    teclado: KeyboardType = KeyboardType.Text,
    acaoTeclado: ImeAction = ImeAction.Next,
    aoConfirmar: (() -> Unit)? = null,
    senha: Boolean = false,
    linhas: Int = 1,
    habilitado: Boolean = true
) {
    var mostrarSenha by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = valor,
        onValueChange = onChange,
        label = { Text(rotulo) },
        modifier = Modifier.fillMaxWidth(),
        enabled = habilitado,
        singleLine = linhas == 1,
        minLines = linhas,
        isError = erro != null,
        supportingText = if (erro != null || dica != null) {
            { Text(erro ?: dica.orEmpty()) }
        } else null,
        visualTransformation = if (senha && !mostrarSenha) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (senha) {
            {
                IconButton(onClick = { mostrarSenha = !mostrarSenha }) {
                    Icon(
                        if (mostrarSenha) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (mostrarSenha) "Ocultar senha" else "Mostrar senha"
                    )
                }
            }
        } else null,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (senha) KeyboardType.Password else teclado,
            imeAction = acaoTeclado
        ),
        keyboardActions = KeyboardActions(onDone = { aoConfirmar?.invoke() })
    )
}

/** Opções lado a lado (chips). opcoes = lista de (valor, rótulo). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LinhaOpcoes(opcoes: List<Pair<String, String>>, selecionado: String, onSelect: (String) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        opcoes.forEach { (valor, rotulo) ->
            FilterChip(
                selected = selecionado == valor,
                onClick = { onSelect(valor) },
                label = { Text(rotulo) },
                leadingIcon = if (selecionado == valor) {
                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                } else null
            )
        }
    }
}

/** Caixa de seleção em que a linha inteira é clicável (área de toque maior). */
@Composable
fun LinhaCheckbox(marcado: Boolean, onChange: (Boolean) -> Unit, texto: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = marcado, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = marcado, onCheckedChange = null)
        Spacer(Modifier.width(8.dp))
        Text(texto, color = Navy)
    }
}

@Composable
fun LinhaValor(rotulo: String, valor: String, negrito: Boolean = false, cor: Color = Navy) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(rotulo, color = if (negrito) Navy else Muted, fontWeight = if (negrito) FontWeight.Bold else FontWeight.Normal)
        Text(valor, color = cor, fontWeight = if (negrito) FontWeight.ExtraBold else FontWeight.SemiBold)
    }
}

@Composable
fun CartaoPreco(nome: String, preco: String, descricao: String, itens: List<String> = emptyList()) {
    CartaoBranco {
        Text(nome, color = Navy, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(preco, color = Blue, fontWeight = FontWeight.ExtraBold, fontSize = 25.sp)
            Spacer(Modifier.width(6.dp))
            Text("por placa", color = Muted, fontSize = 13.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
        Text(descricao, color = Muted, fontSize = 14.sp)
        itens.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Success, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(item, color = Navy, fontSize = 14.sp)
            }
        }
    }
}
