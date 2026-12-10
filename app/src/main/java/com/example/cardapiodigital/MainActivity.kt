package com.example.cardapiodigital

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.cardapiodigital.dados.CardapioRepository
import com.example.cardapiodigital.ui.CardapioApp
import com.example.cardapiodigital.ui.CardapioViewModel

class MainActivity : ComponentActivity() {
    private val modelo: CardapioViewModel by viewModels {
        viewModelFactory {
            initializer {
                val repo = CardapioRepository(applicationContext.assets)
                CardapioViewModel(repo::carregar, createSavedStateHandle())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val barras = SystemBarStyle.light(Color.TRANSPARENT, Color.argb(110, 0, 0, 0))
        enableEdgeToEdge(statusBarStyle = barras, navigationBarStyle = barras)
        setContent { CardapioApp(modelo) }
    }
}
