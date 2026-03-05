package com.chenao.eam.laboratoriodos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chenao.eam.laboratoriodos.ui.theme.LaboratorioDosTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaboratorioDosTheme {
                ImcScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImcScreen() {
    // Estado de los tres campos (campos)
    var nombre by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }
    var estatura by remember { mutableStateOf("") }

    var resultado by remember { mutableStateOf<Triple<String, Double, String>?>(null) }

    // Estado del snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Logica para el calculo
    val onCalcular: () -> Unit = {
        val pesoNum = peso.toDoubleOrNull()
        val estaturaNum = estatura.toDoubleOrNull()

        if (pesoNum == null || estaturaNum == null || estaturaNum == 0.0) {
            scope.launch { snackbarHostState.showSnackbar("Ingrese datos validos") }
        } else {
            val imc = pesoNum / (estaturaNum * estaturaNum)
            val categoria = when {
                imc < 18.5 -> "Bajo peso"
                imc < 25.0 -> "Normal"
                imc < 30.0 -> "Sobrepeso"
                else       -> "Obesidad"
            }
            resultado = Triple(nombre, imc, categoria)
            scope.launch { snackbarHostState.showSnackbar("Calculo realizado correctamente") }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("CalculadoraIMC") })
        },
        floatingActionButton = {
            BotonCalcularImc(onCalcular = onCalcular)
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FormularioImc(
                nombre = nombre,
                peso = peso,
                estatura = estatura,
                onNombreChange = { nombre = it },
                onPesoChange = { peso = it },
                onEstaturaChange = { estatura = it }
            )

            resultado?.let {
                ResultadoImc(nombre = it.first, imc = it.second, categoria = it.third)
            }
        }
    }
}

// Formulario IMC
@Composable
fun FormularioImc(
    nombre: String,
    peso: String,
    estatura: String,
    onNombreChange: (String) -> Unit,
    onPesoChange: (String) -> Unit,
    onEstaturaChange: (String) -> Unit
) {
    OutlinedTextField(
        value = nombre,
        onValueChange = onNombreChange,
        label = { Text("Nombre") },
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = peso,
        onValueChange = onPesoChange,
        label = { Text("Peso (kg)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = estatura,
        onValueChange = onEstaturaChange,
        label = { Text("Estatura (m)") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
}

// Resultado
@Composable
fun ResultadoImc(nombre: String, imc: Double, categoria: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Nombre: $nombre", fontSize = 18.sp)
            Text("IMC: ${"%.2f".format(imc)}", fontSize = 18.sp)
            Text("Categoría: $categoria", fontSize = 18.sp)
        }
    }
}

// Boton
@Composable
fun BotonCalcularImc(onCalcular: () -> Unit) {
    FloatingActionButton(onClick = onCalcular) {
        Text("Iniciar", modifier = Modifier.padding(horizontal = 8.dp))
    }
}