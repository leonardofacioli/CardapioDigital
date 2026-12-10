package com.example.cardapiodigital.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cardapiodigital.R

internal val CoresDaCasa = lightColorScheme(
    primary = Color(0xFF8A341D), onPrimary = Color.White,
    primaryContainer = Color(0xFFF7DBC3), onPrimaryContainer = Color(0xFF4B2517),
    secondary = Color(0xFF3E5B42), onSecondary = Color.White,
    background = Color(0xFFFFF8EE), onBackground = Color(0xFF30241F),
    surface = Color(0xFFFFFCF7), onSurface = Color(0xFF30241F),
    surfaceVariant = Color(0xFFF3E5D3), onSurfaceVariant = Color(0xFF5E5147),
    outlineVariant = Color(0xFFD9C7B5)
)

@Composable
internal fun Selo(texto: String) {
    Text(texto, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
        letterSpacing = 1.1.sp, color = MaterialTheme.colorScheme.secondary)
}

@Composable
internal fun Titulo(texto: String) {
    Text(texto, modifier = Modifier.semantics { heading() },
        style = MaterialTheme.typography.headlineLarge, fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold)
}

@Composable
internal fun Ilustracao(tipo: String, modifier: Modifier) {
    val recurso = when (tipo) {
        "burger" -> R.drawable.prato_burger
        "pizza" -> R.drawable.prato_pizza
        "salada" -> R.drawable.prato_salada
        else -> R.drawable.ic_cardapio
    }
    Image(painterResource(recurso), contentDescription = null,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
            .padding(6.dp))
}

@Composable
internal fun BarraVoltar(onVoltar: () -> Unit) {
    TextButton(onClick = onVoltar) { Text("‹  Voltar") }
}

@Composable
internal fun EstadoCentral(titulo: String, mensagem: String, acao: String? = null, clique: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)) {
        Text(titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(mensagem, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (acao != null) Button(onClick = clique) { Text(acao) }
    }
}

@Composable
internal fun ComCatalogo(
    catalogo: Catalogo,
    tentar: () -> Unit,
    conteudo: @Composable (Catalogo.Disponivel) -> Unit
) {
    when (catalogo) {
        Catalogo.Carregando -> Column(Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Text("Carregando cardápio…")
        }
        Catalogo.Erro -> EstadoCentral("Não foi possível abrir o cardápio",
            "Confira novamente o cardápio da casa.", "Tentar novamente", tentar)
        Catalogo.Vazio -> EstadoCentral("Sem pratos no momento",
            "Nenhum prato foi publicado neste cardápio.", "Abrir cardápio da casa", tentar)
        is Catalogo.Disponivel -> conteudo(catalogo)
    }
}
