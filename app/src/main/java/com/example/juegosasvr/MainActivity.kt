package com.example.juegosasvr

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.juegosasvr.ui.theme.JuegosASVRTheme
import  androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Timer
import kotlin.random.Random


class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JuegosASVRTheme {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val canNavigateBack = navBackStackEntry?.destination?.route != Screen.Home.route
                Scaffold(modifier = Modifier.fillMaxSize(),
                    topBar = {TopAppBar(title = {Text("Juegos")},
                        navigationIcon = {if(canNavigateBack){
                            IconButton(onClick = {navController.popBackStack()}) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                        } })}
                ) { innerPadding ->
                    NavHost (
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(route = Screen.Home.route){ Home(navController) }
                        composable(route = Screen.Buscaminas.route){ Buscaminas(navController, mensaje = {mensaje()}) }
                        composable(route = Screen.EncuentraTopo.route){ EncuentraTopo(navController) }
                    }
                }
            }
        }
    }
    fun mensaje() {
        Toast.makeText(this, "No mina", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun Home(navController: NavController) {
    Column(modifier = Modifier.fillMaxSize(),
        verticalArrangement =  Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally)
    {
        Button(onClick = {navController.navigate(Screen.Buscaminas.route)})
        { Text("Ir a Buscaminas")}
        Button(onClick = {navController.navigate(Screen.EncuentraTopo.route)})
        { Text("Ir a Encuentra el Topo")}
    }
}

@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun Buscaminas(navController: NavController, mensaje : () -> Unit) {
    val columnas = 6
    val filas = 10

    var estadoBotones = remember { List(filas*columnas) { mutableStateOf(true) } }
    var minas = remember { List(filas*columnas){mutableStateOf(asignaMina())} }
    var verAlerta = remember { mutableStateOf(false) }
    var atinados = remember {mutableStateOf(0)}
    var verGanar = remember { mutableStateOf(false)}

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    )
    {
        for (i in 1..filas) {
            Row (modifier = Modifier.weight(.1f).fillMaxSize()) {
                for(j in 1..columnas){
                    val index = (i-1) * columnas + j - 1
                    Button(onClick = {
                        estadoBotones[index].value = !estadoBotones[index].value
                        if(!minas[index].value){
                            mensaje()
                            atinados.value += 1
                            if(atinados.value.toDouble() / (filas*columnas).toDouble() > 0.5) verGanar.value = true
                        }
                        else verAlerta.value = true
                    }, modifier = Modifier.weight(1f).fillMaxSize().padding(2.dp), shape = RectangleShape, enabled = estadoBotones[index].value){
                        Text(if (!estadoBotones[index].value && minas[index].value) "O" else "X",
                            style = TextStyle(fontSize = 24.sp), color = if(!estadoBotones[index].value && minas[index].value) Color.Red else Color.Black)
                    }
                }
            }
        }

    }

    if(verAlerta.value){
        AlertDialog(onDismissRequest = {verAlerta.value = false},
            title = {Text(text = "Perdiste")}, text = {Text(text = "Encontraste una mina")},
            confirmButton = { Button(onClick = {
                verAlerta.value = false
                verGanar.value = false
                atinados.value = 0
                estadoBotones.forEach{it.value = true}
                minas.forEach { it.value = asignaMina() }
            }) { Text(text = "Reiniciar juego")} })
    }

    if(verGanar.value){
        AlertDialog(onDismissRequest = {verGanar.value = false},
            title = {Text(text = "Ganaste")}, text = {Text(text = "Acabaste el tablero")},
            confirmButton = { Button(onClick = {
                verAlerta.value = false
                verGanar.value = false
                estadoBotones.forEach{it.value = true}
                minas.forEach { it.value = asignaMina() }
                atinados.value = 0
            }) { Text(text = "Reiniciar juego")} })
    }
}



fun asignaMina() : Boolean {
    val numeroRandom = Random.nextInt(10)
    return (numeroRandom > 7)
}

@Composable
fun EncuentraTopo(navController: NavController) {
    val columnas = 3
    val filas = 3
    val tiempoLimite = 2000L // 2 segundos por turno

    var estadoBotones = remember { List(filas * columnas) { mutableStateOf(false) } }
    var verAlerta = remember { mutableStateOf(false) }
    var atinados = remember { mutableStateOf(0) }
    var topoActual = remember { mutableStateOf(-1) }
    val scope = rememberCoroutineScope()
    var jobTimer = remember { mutableStateOf<Job?>(null) }

    // Función para apagar el topo anterior y encender uno nuevo
    fun asignarNuevoTopo() {
        // Apagar topo anterior
        if (topoActual.value != -1) {
            estadoBotones[topoActual.value].value = false
        }

        // Elegir nuevo topo aleatorio distinto al actual
        val nuevoIndex = (0 until filas * columnas)
            .filter { it != topoActual.value }
            .random()

        topoActual.value = nuevoIndex
        estadoBotones[nuevoIndex].value = true
    }

    fun iniciarTimer() {
        // Cancelar timer anterior si existe
        jobTimer.value?.cancel()

        jobTimer.value = scope.launch {
            delay(tiempoLimite)
            // Si llega aquí, el jugador no dio click a tiempo
            verAlerta.value = true
            estadoBotones.forEach { it.value = false }
        }
    }

    fun iniciarJuego() {
        asignarNuevoTopo()
        iniciarTimer()
    }

    // Iniciar el juego al entrar al composable
    LaunchedEffect (Unit) {
        iniciarJuego()
    }

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Puntos: ${atinados.value}", style = TextStyle(fontSize = 20.sp))
        Spacer(modifier = Modifier.height(8.dp))

        for (i in 1..filas) {
            Row(modifier = Modifier.weight(.1f).fillMaxSize()) {
                for (j in 1..columnas) {
                    val index = (i - 1) * columnas + j - 1
                    Button(
                        onClick = {
                            if (estadoBotones[index].value) { // Solo suma si clickea el topo
                                atinados.value += 1
                                asignarNuevoTopo()
                                iniciarTimer() // Reiniciar timer al acertar
                            }
                        },
                        modifier = Modifier.weight(1f).fillMaxSize().padding(2.dp),
                        shape = RectangleShape
                    ) {
                        Text(
                            if (estadoBotones[index].value) "O" else "X",
                            style = TextStyle(fontSize = 24.sp),
                            color = if (!estadoBotones[index].value) Color.Red else Color.Black
                        )
                    }
                }
            }
        }
    }

    if (verAlerta.value) {
        AlertDialog(
            onDismissRequest = { verAlerta.value = false },
            title = { Text(text = "Perdiste") },
            text = { Text(text = "Puntuación: ${atinados.value}") },
            confirmButton = {
                Button(onClick = {
                    verAlerta.value = false
                    atinados.value = 0
                    estadoBotones.forEach { it.value = false }
                    topoActual.value = -1
                    iniciarJuego() // Reiniciar juego
                }) { Text(text = "Reiniciar juego") }
            }
        )
    }
}

@Preview(showBackground = true)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomePreview() {
    JuegosASVRTheme {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val canNavigateBack = navBackStackEntry?.destination?.route != Screen.Home.route
        Scaffold(modifier = Modifier.fillMaxSize(),
            topBar = {TopAppBar(title = {Text("Juegos")},
                navigationIcon = {if(canNavigateBack){
                    IconButton(onClick = {navController.popBackStack()}) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                } })}
        ) { innerPadding ->
            NavHost (
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(route = Screen.Home.route){ Home(navController) }
                composable(route = Screen.Buscaminas.route){ Buscaminas(navController, mensaje = {}) }
                composable(route = Screen.EncuentraTopo.route){ EncuentraTopo(navController) }
            }
        }
    }
}