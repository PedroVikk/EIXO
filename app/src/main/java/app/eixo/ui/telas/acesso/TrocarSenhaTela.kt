package app.eixo.ui.telas.acesso

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Key
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.ImeAction
import app.eixo.dados.Sessao
import app.eixo.dados.Usuario
import app.eixo.ui.componentes.EixoAlerta
import app.eixo.ui.componentes.EixoBotao
import app.eixo.ui.componentes.EixoCabecalho
import app.eixo.ui.componentes.EixoCampoSenha
import app.eixo.ui.componentes.EixoRodapeAcao
import app.eixo.ui.componentes.EixoTela
import app.eixo.ui.componentes.Tom
import app.eixo.ui.componentes.VarianteBotao

/** Mínimo do Firebase Authentication; vale também sem ele, para a regra ser uma só. */
const val TAMANHO_MINIMO_SENHA = 6

/** Erro da senha nova, ou null se ela serve. [provisoria] é a senha com que a pessoa entrou. */
fun erroNovaSenha(nova: String, provisoria: String?): String? = when {
    nova.length < TAMANHO_MINIMO_SENHA -> "Use pelo menos $TAMANHO_MINIMO_SENHA caracteres."
    nova == provisoria -> "A nova senha precisa ser diferente da provisória."
    else -> null
}

/*
 * MÓDULO ACESSO — troca obrigatória da senha provisória no primeiro acesso.
 * Não dá para pular: voltar encerra a sessão e leva ao login.
 */
@Composable
fun TrocarSenhaTela(aoConcluir: (Usuario) -> Unit, aoSair: () -> Unit) {
    val usuario by Sessao.usuario.collectAsState()
    var nova by rememberSaveable { mutableStateOf("") }
    var confirmacao by rememberSaveable { mutableStateOf("") }
    var tentou by rememberSaveable { mutableStateOf(false) }
    var erroGeral by rememberSaveable { mutableStateOf<String?>(null) }
    var salvando by remember { mutableStateOf(false) }

    BackHandler(onBack = aoSair)

    val erroNova = erroNovaSenha(nova, usuario?.senha)
    val erroConfirmacao = if (confirmacao != nova) "As senhas não conferem." else null

    fun salvar() {
        tentou = true
        if (salvando || erroNova != null || erroConfirmacao != null) return
        salvando = true
        Sessao.trocarSenha(nova) { erro ->
            salvando = false
            erroGeral = erro
            if (erro == null) Sessao.usuario.value?.let(aoConcluir)
        }
    }

    EixoTela(
        cabecalho = { EixoCabecalho(titulo = "Criar nova senha", sobretitulo = "Primeiro acesso", aoVoltar = aoSair) },
        rodape = {
            EixoRodapeAcao {
                EixoBotao("Salvar e entrar", aoClicar = ::salvar, carregando = salvando)
                EixoBotao("Sair", aoClicar = aoSair, variante = VarianteBotao.Secundario)
            }
        },
    ) {
        EixoAlerta(
            titulo = "Olá${usuario?.nome?.let { ", $it" } ?: ""}!",
            descricao = "Você entrou com uma senha provisória. Crie uma senha só sua para continuar.",
            icone = Icons.Outlined.Key,
            tom = Tom.Acao,
        )
        erroGeral?.let { EixoAlerta(titulo = it, icone = Icons.Outlined.ErrorOutline, tom = Tom.Critico) }
        EixoCampoSenha(
            valor = nova,
            aoMudar = { nova = it; erroGeral = null },
            rotulo = "Nova senha",
            dica = "Pelo menos $TAMANHO_MINIMO_SENHA caracteres",
            erro = if (tentou) erroNova else null,
            acaoTeclado = ImeAction.Next,
        )
        EixoCampoSenha(
            valor = confirmacao,
            aoMudar = { confirmacao = it; erroGeral = null },
            rotulo = "Confirmar nova senha",
            erro = if (tentou) erroConfirmacao else null,
            acoesTeclado = KeyboardActions(onDone = { salvar() }),
        )
    }
}
