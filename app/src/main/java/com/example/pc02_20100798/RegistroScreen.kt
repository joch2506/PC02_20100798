package com.example.pc02_20100798

// Organiza las importaciones por grupo
import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions // Esta está correcta
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    onGuardado: () -> Unit
) {
    val db = FirebaseFirestore.getInstance()

    var nombre by remember { mutableStateOf("") }
    var ciudad by remember { mutableStateOf("") }
    var estadio by remember { mutableStateOf("") }
    var titulos by remember { mutableStateOf("") }

    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registro de equipo - Liga 1") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del equipo") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = ciudad,
                onValueChange = { ciudad = it },
                label = { Text("Ciudad") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = estadio,
                onValueChange = { estadio = it },
                label = { Text("Estadio") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = titulos,
                onValueChange = { titulos = it.filter { c -> c.isDigit() } },
                label = { Text("Títulos ganados") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (errorMessage != null) {
                Text(
                    text = errorMessage!!,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(
                onClick = {
                    // --- LOGS PARA DEBUGEAR ---
                    Log.d("FIREBASE_TEST", "Botón presionado, validando campos...")

                    if (nombre.isBlank() || ciudad.isBlank() || estadio.isBlank()) {
                        errorMessage = "Completa todos los campos."
                        Log.e("FIREBASE_TEST", "Error: Campos vacíos")
                        return@Button
                    }

                    isSaving = true
                    errorMessage = null

                    Log.d("FIREBASE_TEST", "Preparando objeto para Firestore...")

                    val equipo = hashMapOf(
                        "nombre" to nombre,
                        "ciudad" to ciudad,
                        "estadio" to estadio,
                        "titulos" to (titulos.toIntOrNull() ?: 0)
                    )

                    Log.d("FIREBASE_TEST", "Intentando guardar en Firestore...")

                    db.collection("equipos_liga1")
                        .add(equipo)
                        .addOnSuccessListener {
                            Log.d("FIREBASE_TEST", "Guardado exitosamente en Firestore")

                            isSaving = false

                            // Limpia los campos
                            nombre = ""
                            ciudad = ""
                            estadio = ""
                            titulos = ""

                            Log.d("FIREBASE_TEST", "Limpieza completada, navegando al listado...")

                            onGuardado()
                        }
                        .addOnFailureListener { e ->
                            isSaving = false
                            errorMessage = "Error al guardar: ${e.localizedMessage}"

                            Log.e(
                                "FIREBASE_TEST",
                                "ERROR Firestore: ${e.localizedMessage}"
                            )
                        }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ){
                Text(if (isSaving) "Guardando..." else "Guardar")
            }
        }
    }
}
