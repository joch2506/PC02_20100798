package com.example.pc02_20100798

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListadoScreen() {
    val db = FirebaseFirestore.getInstance()


    // Lista de equipos en memoria
    val equipos = remember { mutableStateListOf<Equipo>() }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Escuchamos los cambios de la colección en Firestore
    LaunchedEffect(Unit) {
        db.collection("equipos_liga1")
            .get()
            .addOnSuccessListener { result ->
                equipos.clear()
                for (doc in result) {
                    val equipo = Equipo(
                        id = doc.id,
                        nombre = doc.getString("nombre") ?: "",
                        ciudad = doc.getString("ciudad") ?: "",
                        estadio = doc.getString("estadio") ?: "",
                        titulos = (doc.getLong("titulos") ?: 0L).toInt()
                    )
                    equipos.add(equipo)
                }
                isLoading = false
            }
            .addOnFailureListener { e ->
                isLoading = false
                errorMessage = "Error leyendo datos: ${e.message}"
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Equipos registrados - Liga 1") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            when {
                isLoading -> {
                    Text("Cargando equipos...")
                }
                errorMessage != null -> {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                equipos.isEmpty() -> {
                    Text("No hay equipos registrados aún.")
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(equipos) { equipo ->
                            EquipoCard(equipo)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EquipoCard(equipo: Equipo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = equipo.nombre, style = MaterialTheme.typography.titleMedium)
            Text(text = "Ciudad: ${equipo.ciudad}")
            Text(text = "Estadio: ${equipo.estadio}")
            Text(text = "Títulos: ${equipo.titulos}")
        }
    }
}
