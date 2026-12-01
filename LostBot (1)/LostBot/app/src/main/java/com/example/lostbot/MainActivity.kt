package com.example.lostbot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class Estudiante(
    val nombre: String,
    val electivo: String,
    val sala: String,
    val horario: String
)

private val estudiantes = listOf(
    Estudiante("Martina González", "Biología", "Sala 12", "Lunes 10:00 - 11:30"),
    Estudiante("Tomás Pérez", "Matemáticas", "Sala 8", "Martes 09:00 - 10:30"),
    Estudiante("Sofía Muñoz", "Historia", "Sala 15", "Miércoles 11:00 - 12:30"),
    Estudiante("Benjamín Rojas", "Física", "Laboratorio 2", "Jueves 10:00 - 11:30"),
    Estudiante("Isidora Soto", "Biología", "Sala 12", "Lunes 10:00 - 11:30"),
    Estudiante("Lucas Fernández", "Matemáticas", "Sala 8", "Martes 09:00 - 10:30"),
    Estudiante("Antonia Díaz", "Historia", "Sala 15", "Miércoles 11:00 - 12:30"),
    Estudiante("Vicente Silva", "Física", "Laboratorio 2", "Jueves 10:00 - 11:30")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                LostBotApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LostBotApp() {
    var pantalla by remember { mutableIntStateOf(0) }
    var busqueda by remember { mutableStateOf("") }
    var estudianteSeleccionado by remember { mutableStateOf<Estudiante?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text("LostBot", fontWeight = FontWeight.Bold)
            })
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = pantalla == 0,
                    onClick = { pantalla = 0 },
                    icon = { Text("⌕") },
                    label = { Text("Buscar") }
                )
                NavigationBarItem(
                    selected = pantalla == 1,
                    onClick = { pantalla = 1 },
                    icon = { Text("▦") },
                    label = { Text("Electivos") }
                )
                NavigationBarItem(
                    selected = pantalla == 2,
                    onClick = { pantalla = 2 },
                    icon = { Text("◷") },
                    label = { Text("Horarios") }
                )
                NavigationBarItem(
                    selected = pantalla == 3,
                    onClick = { pantalla = 3 },
                    icon = { Text("ⓘ") },
                    label = { Text("Información") }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            when (pantalla) {
                0 -> PantallaBuscar(
                    busqueda = busqueda,
                    onBusquedaChange = { busqueda = it },
                    onSeleccionar = { estudianteSeleccionado = it }
                )
                1 -> PantallaElectivos()
                2 -> PantallaHorarios()
                else -> PantallaInformacion()
            }
        }

        estudianteSeleccionado?.let { estudiante ->
            AlertDialog(
                onDismissRequest = { estudianteSeleccionado = null },
                title = { Text(estudiante.nombre) },
                text = {
                    Column {
                        Text("Electivo: ${estudiante.electivo}")
                        Text("Sala: ${estudiante.sala}")
                        Text("Horario: ${estudiante.horario}")
                    }
                },
                confirmButton = {
                    TextButton(onClick = { estudianteSeleccionado = null }) {
                        Text("Cerrar")
                    }
                }
            )
        }
    }
}

@Composable
fun PantallaBuscar(
    busqueda: String,
    onBusquedaChange: (String) -> Unit,
    onSeleccionar: (Estudiante) -> Unit
) {
    Text("Buscar estudiante", style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = busqueda,
        onValueChange = onBusquedaChange,
        label = { Text("Nombre del estudiante") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Spacer(Modifier.height(16.dp))

    val resultados = estudiantes.filter {
        it.nombre.contains(busqueda.trim(), ignoreCase = true)
    }
    Text("Resultados: ${resultados.size}")
    Spacer(Modifier.height(8.dp))

    LazyColumn {
        items(resultados) { estudiante ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clickable { onSeleccionar(estudiante) }
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(estudiante.nombre, fontWeight = FontWeight.Bold)
                    Text("Electivo: ${estudiante.electivo}")
                    Text("Sala: ${estudiante.sala}")
                    Text("Toca para ver detalles",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun PantallaElectivos() {
    Text("Electivos disponibles", style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    val electivos = estudiantes.map { it.electivo }.distinct()

    LazyColumn {
        items(electivos) { electivo ->
            val alumnos = estudiantes.filter { it.electivo == electivo }
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(electivo, fontWeight = FontWeight.Bold)
                    Text("Sala: ${alumnos.first().sala}")
                    Text("Estudiantes inscritos: ${alumnos.size}")
                }
            }
        }
    }
}

@Composable
fun PantallaHorarios() {
    Text("Horarios de clases", style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    val electivos = estudiantes.map { it.electivo }.distinct()

    LazyColumn {
        items(electivos) { electivo ->
            val clase = estudiantes.first { it.electivo == electivo }
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(electivo, fontWeight = FontWeight.Bold)
                    Text("Día y hora: ${clase.horario}")
                    Text("Ubicación: ${clase.sala}")
                }
            }
        }
    }
}

@Composable
fun PantallaInformacion() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("LostBot", style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(16.dp))
        Text("Sistema de apoyo para inspectores y profesores.")
        Spacer(Modifier.height(12.dp))
        Text(
            "Permite encontrar rápidamente a los estudiantes, consultar sus " +
                "electivos y conocer las salas y horarios."
        )
        Spacer(Modifier.height(20.dp))
        Text("Versión 1.0")
        Text("Datos ficticios de demostración")
    }
}
