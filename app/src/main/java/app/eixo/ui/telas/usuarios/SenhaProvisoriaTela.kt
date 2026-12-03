package app.eixo.ui.telas.usuarios

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.eixo.dados.Dados
import app.eixo.dados.Perfil
import app.eixo.ui.componentes.EixoAlerta
import app.eixo.ui.componentes.EixoBotao
import app.eixo.ui.componentes.EixoCabecalho
import app.eixo.ui.componentes.EixoEstadoVazio
import app.eixo.ui.componentes.EixoNotaRodape
import app.eixo.ui.componentes.EixoRodapeAcao
import app.eixo.ui.componentes.EixoRotuloSecao
import app.eixo.ui.componentes.EixoTela
import app.eixo.ui.componentes.Tom
import app.eixo.ui.componentes.VarianteBotao
import app.eixo.ui.design.Eixo
import app.eixo.ui.design.EixoRaio
import app.eixo.ui.design.EixoTipo
import java.security.SecureRandom

private const val ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789" // sem 0/O, 1/l/I
private const val TAMANHO_SENHA = 8

/** Senha aleatória de 8 caracteres, sem símbolos que se confundem ao ler ou ditar. */
fun gerarSenhaProvisoria(): String {
    val aleatorio = SecureRandom()
    return String(CharArray(TAMANHO_SENHA) { ALFABETO[aleatorio.nextInt(ALFABETO.length)] })
}

/**
 * Mostrada logo após cadastrar uma pessoa. O administrador copia ou compartilha a senha
 * e entrega ao funcionário (ou outro administrador).
 */
@Composable
fun SenhaProvisoriaTela(usuarioId: String, aoConcluir: () -> Unit) {
    val c = Eixo.cores
    val usuario = remember(usuarioId) { Dados.usuarios.buscar(usuarioId) }
    val senha = usuario?.senha

    if (usuario == null || senha == null) {
        EixoTela(cabecalho = { EixoCabecalho(titulo = "Senha provisória", sobretitulo = "Pessoas", aoVoltar = aoConcluir) }) {
            EixoEstadoVazio(
                icone = Icons.Outlined.ErrorOutline,
                titulo = "Senha não encontrada",
                descricao = "Não há senha provisória para este cadastro.",
                acao = { EixoBotao("Voltar para a lista", aoClicar = aoConcluir, variante = VarianteBotao.Secundario) },
            )
        }
        return
    }

    val contexto = LocalContext.current
    val areaTransferencia = LocalClipboardManager.current
    var copiada by rememberSaveable { mutableStateOf(false) }

    val tipoAcesso = if (usuario.perfil == Perfil.MOTORISTA) "Matrícula" else "E-mail"
    val mensagem = "Olá, ${usuario.nome}! Seu acesso ao app Eixo foi criado.\n" +
        "$tipoAcesso: ${usuario.login}\nSenha provisória: $senha"

    EixoTela(
        cabecalho = {
            EixoCabecalho(
                titulo = "Senha provisória",
                sobretitulo = "Cadastro concluído",
            )
        },
        rodape = {
            EixoRodapeAcao {
                EixoBotao(
                    texto = if (copiada) "Senha copiada" else "Copiar senha",
                    aoClicar = {
                        areaTransferencia.setText(AnnotatedString(senha))
                        copiada = true
                    },
                    icone = if (copiada) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                )
                EixoBotao(
                    texto = "Compartilhar acesso",
                    aoClicar = {
                        val envio = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, mensagem)
                        }
                        contexto.startActivity(Intent.createChooser(envio, "Enviar acesso"))
                    },
                    variante = VarianteBotao.Secundario,
                    icone = Icons.Outlined.Share,
                )
                EixoBotao("Concluir", aoClicar = aoConcluir, variante = VarianteBotao.Secundario)
                EixoNotaRodape("Esta senha não será mostrada novamente")
            }
        },
    ) {
        EixoAlerta(
            titulo = "Entregue esta senha a ${usuario.nome}",
            descricao = "Envie por um canal seguro. Ela é o primeiro acesso ao app.",
            icone = Icons.Outlined.Key,
            tom = Tom.Acao,
        )

        EixoRotuloSecao("Acesso")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(EixoRaio.md)
                .background(c.superficie)
                .border(1.dp, c.borda, EixoRaio.md)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(tipoAcesso.uppercase(), style = EixoTipo.microRotulo, color = c.textoTenue)
            Text(usuario.login, style = EixoTipo.dado, color = c.texto, textAlign = TextAlign.Center)
            Text("SENHA PROVISÓRIA", style = EixoTipo.microRotulo, color = c.textoTenue, modifier = Modifier.padding(top = 14.dp))
            SelectionContainer {
                Text(senha, style = EixoTipo.dadoGrande, color = c.acao, textAlign = TextAlign.Center)
            }
        }
    }
}
