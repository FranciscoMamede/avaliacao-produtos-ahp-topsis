package br.ufu.facom.decideplus.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import br.ufu.facom.decideplus.ui.theme.DecideColors

/** Esqueleto comum: barra de etapas no topo, ação fixa no rodapé e lista rolável. */
@Composable
fun StepScaffold(
    step: Int,
    onBack: (() -> Unit)?,
    bottomBar: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    // Sem barra de ação, o conteúdo precisa desviar da barra de navegação do sistema.
    val extraBottom = if (bottomBar == null) {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    } else 0.dp
    Scaffold(
        containerColor = DecideColors.Background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = { DecideTopBar(step = step, onBack = onBack) },
        bottomBar = bottomBar ?: {}
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp + extraBottom),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

/** Exibido se uma tela do fluxo for aberta sem categoria selecionada. */
@Composable
fun MissingCategory(onBack: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TextButton(onClick = onBack) {
            Text("Selecione uma categoria para continuar", style = MaterialTheme.typography.labelLarge)
        }
    }
}
