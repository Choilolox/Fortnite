package com.example.holacompose.ui.screen

import android.os.CountDownTimer
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.holacompose.R
import com.example.holacompose.local.AppDatabase
import com.example.holacompose.local.FortniteEntryEntity
import com.example.holacompose.model.CosmeticItem
import com.example.holacompose.model.FortniteEntry
import com.example.holacompose.network.ApiClient
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.*

@Composable
fun TiendaFortniteScreen(navController: androidx.navigation.NavController) {
    val context = LocalContext.current
    val db = remember { AppDatabase.getDatabase(context) }

    var tienda by remember { mutableStateOf<List<FortniteEntry>>(emptyList()) }
    var imagenes by remember { mutableStateOf<List<CosmeticItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var countdownText by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }

    // ⏱ Contador regresivo
    LaunchedEffect(Unit) {
        val targetTime = Calendar.getInstance(TimeZone.getTimeZone("America/Mexico_City")).apply {
            if (get(Calendar.HOUR_OF_DAY) >= 18) add(Calendar.DATE, 1)
            set(Calendar.HOUR_OF_DAY, 18)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis

        object : CountDownTimer(targetTime - System.currentTimeMillis(), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val hours = millisUntilFinished / (1000 * 60 * 60)
                val minutes = (millisUntilFinished / (1000 * 60)) % 60
                val seconds = (millisUntilFinished / 1000) % 60
                countdownText = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            }

            override fun onFinish() {
                countdownText = "Actualizando..."
            }
        }.start()
    }

    // 🚀 Cargar datos con soporte offline
    LaunchedEffect(Unit) {
        isLoading = true
        try {
            withContext(Dispatchers.IO) {
                val tiendaResponse = ApiClient.retrofit.getTienda()
                val imagenesResponse = ApiClient.retrofit.getCosmeticos()

                tienda = tiendaResponse.data.entries
                imagenes = imagenesResponse.data

                // 🧠 Guardar en Room
                db.fortniteItemDao().clear()
                val entidades = tienda.map { FortniteEntryEntity.from(it) }
                db.fortniteItemDao().insertAll(entidades)

                Log.d("FORTNITE_API", "✅ Tienda: ${tienda.size}")
            }
        } catch (e: Exception) {
            Log.e("FORTNITE_API", "❌ Error al cargar tienda: $e")
            errorMessage = "Sin conexión. Mostrando datos guardados."
            tienda = withContext(Dispatchers.IO) {
                db.fortniteItemDao().getAll().map { it.toEntry() }
            }
        }
        isLoading = false

        errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            errorMessage = null
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0D47A1), Color(0xFF42A5F5))
                    )
                )
        ) {
            when {
                isLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color.White)
                    }
                }

                tienda.isEmpty() -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No hay objetos para mostrar.", color = Color.White)
                    }
                }

                else -> {
                    Column(modifier = Modifier.fillMaxSize()) {

                        // 🌟 CONTADOR visual
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        listOf(Color(0xFF3F51B5), Color(0xFF00BCD4))
                                    ),
                                    shape = MaterialTheme.shapes.medium
                                )
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "⏳ CAMBIO DE TIENDA EN: $countdownText",
                                color = Color.White,
                                style = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }

                        // 🔍 BARRA DE BÚSQUEDA estilizada
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("🔍 Buscar ítem") },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = Color(0xFF1E88E5),
                                focusedContainerColor = Color(0xFF1976D2),
                                unfocusedLabelColor = Color.White,
                                focusedLabelColor = Color.Yellow,
                                cursorColor = Color.White,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        val tiendaFiltrada = tienda.filter {
                            it.devName.contains(searchQuery, ignoreCase = true)
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 160.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            contentPadding = PaddingValues(8.dp)
                        ) {
                            items(tiendaFiltrada) { item ->
                                val posiblesNombres = item.devName
                                    .replace("VIRTUAL", "", ignoreCase = true)
                                    .replace(Regex("for\\s.+$", RegexOption.IGNORE_CASE), "")
                                    .split(",", "1 x", "+")
                                    .map { it.trim() }
                                    .filter { it.isNotEmpty() }

                                val imagen = posiblesNombres.firstNotNullOfOrNull { nombreParcial ->
                                    imagenes.find { it.name.equals(nombreParcial, ignoreCase = true) }
                                        ?.images?.icon
                                        ?.takeIf { url -> !url.contains("character_freightcalf") }
                                }

                                FortniteEntryCard(
                                    nombre = "VER MÁS",
                                    precio = item.finalPrice,
                                    imageUrl = imagen,
                                    onClick = {
                                        val json = Gson().toJson(item)
                                        val encoded = URLEncoder.encode(json, StandardCharsets.UTF_8.toString())
                                        navController.navigate("detalle/$encoded")
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FortniteEntryCard(nombre: String, precio: Int, imageUrl: String?, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF1976D2), Color(0xFF64B5F6))
                    )
                )
                .padding(12.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AsyncImage(
                    model = imageUrl ?: R.drawable.placeholder,
                    contentDescription = nombre,
                    modifier = Modifier
                        .size(90.dp)
                        .padding(bottom = 8.dp)
                )

                Text(
                    text = nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "$precio V-BUCKS",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )
            }
        }
    }
}
