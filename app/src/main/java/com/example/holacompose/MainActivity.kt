package com.example.holacompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import com.example.holacompose.model.FortniteEntry
import com.example.holacompose.ui.screen.TiendaFortniteScreen
import com.example.holacompose.ui.theme.HolaComposeTheme
import com.google.gson.Gson
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.example.holacompose.ui.screen.PantallaDetallesItem

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HolaComposeTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "inicio") {
                    composable("inicio") {
                        PantallaInicio {
                            navController.navigate("tienda")
                        }
                    }

                    composable("tienda") {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 })
                        ) {
                            TiendaFortniteScreen(navController)
                        }
                    }

                    composable(
                        route = "detalle/{json}",
                        arguments = listOf(navArgument("json") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val jsonEncoded = backStackEntry.arguments?.getString("json") ?: ""
                        val json = URLDecoder.decode(jsonEncoded, StandardCharsets.UTF_8.toString())
                        val item = Gson().fromJson(json, FortniteEntry::class.java)
                        PantallaDetallesItem(item)
                    }
                }
            }
        }
    }
}

@Composable
fun PantallaInicio(onNavigate: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF4B0082), Color(0xFF8A2BE2), Color(0xFF20B2AA))
                )
            )
            .padding(horizontal = 24.dp, vertical = 36.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "FORTNITE ITEM SHOP",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 48.dp)
            )

            Button(
                onClick = onNavigate,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF8C00)),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .widthIn(min = 220.dp, max = 300.dp)
                    .height(56.dp)
            ) {
                Text("Entrar a la Tienda", color = Color.White)
            }
        }
    }
}
