package com.example.tresenraya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

// Define los 3 niveles de dificultad disponibles cuando se juega contra la IA
enum class Dificultad(val etiqueta: String) {
    FACIL("Fácil"),
    MEDIO("Medio"),
    DIFICIL("Difícil")
}

// Actividad principal: punto de entrada de la aplicación en Android
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                JuegoTresEnRaya()
            }
        }
    }
}

@Composable
fun JuegoTresEnRaya() {
    // =========================================================================
    // 1. ESTADOS DEL JUEGO (Memoria reactiva de Jetpack Compose)
    // =========================================================================
    var tablero by remember { mutableStateOf(List(9) { "" }) }
    var turnoActual by remember { mutableStateOf("X") }
    var resultado by remember { mutableStateOf<String?>(null) }
    var lineaGanadora by remember { mutableStateOf<List<Int>>(emptyList()) }

    // Modo de juego e Inteligencia Artificial
    var contraIA by remember { mutableStateOf(false) }
    var dificultad by remember { mutableStateOf(Dificultad.MEDIO) }

    // Modo Relámpago (5 segundos por turno humano)
    val tiempoLimite = 5
    var modoRelampago by remember { mutableStateOf(false) }
    var tiempoRestante by remember { mutableIntStateOf(tiempoLimite) }

    // Marcador acumulativo y rachas de victorias consecutivas
    var puntosX by remember { mutableIntStateOf(0) }
    var puntosO by remember { mutableIntStateOf(0) }
    var rachaX by remember { mutableIntStateOf(0) }
    var rachaO by remember { mutableIntStateOf(0) }

    // Ventanas de advertencia para los botones de reinicio
    var mostrarDialogoReinicio by remember { mutableStateOf(false) }
    var mostrarDialogoTablero by remember { mutableStateOf(false) }

    // =========================================================================
    // 2. PALETA DE COLORES (Estilo Dark Arcade)
    // =========================================================================
    val fondoDegradado = Brush.verticalGradient(
        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
    )
    val colorSuperficie = Color(0xFF1E293B)
    val colorCasilla = Color(0xFF0F172A)
    val colorX = Color(0xFF38BDF8)         // Cian eléctrico para X
    val colorO = Color(0xFFFB7185)         // Coral vibrante para O
    val colorGanador = Color(0xFF10B981)   // Verde esmeralda para la línea ganadora
    val colorRelampago = Color(0xFFF59E0B) // Ámbar para el temporizador y las rachas

    // =========================================================================
    // 3. FUNCIONES DE LÓGICA DE PARTIDA
    // =========================================================================
    fun reiniciarTablero() {
        tablero = List(9) { "" }
        turnoActual = "X"
        resultado = null
        lineaGanadora = emptyList()
        tiempoRestante = tiempoLimite
    }

    fun realizarJugada(indice: Int) {
        val nuevoTablero = tablero.toMutableList()
        nuevoTablero[indice] = turnoActual
        tablero = nuevoTablero

        val (nuevoResultado, combo) = evaluarTablero(nuevoTablero)
        if (nuevoResultado != null) {
            resultado = nuevoResultado
            lineaGanadora = combo
            when (nuevoResultado) {
                "X" -> {
                    puntosX++
                    rachaX++
                    rachaO = 0
                }
                "O" -> {
                    puntosO++
                    rachaO++
                    rachaX = 0
                }
                "Empate" -> {
                    rachaX = 0
                    rachaO = 0
                }
            }
        } else {
            turnoActual = if (turnoActual == "X") "O" else "X"
        }
    }

    // =========================================================================
    // 4. CORRUTINAS (Turno de la IA y Temporizador Relámpago)
    // =========================================================================
    LaunchedEffect(turnoActual, contraIA, resultado) {
        if (contraIA && turnoActual == "O" && resultado == null) {
            delay(450)
            val movimientoIA = calcularMovimientoIA(tablero, dificultad)
            if (movimientoIA != -1) {
                realizarJugada(movimientoIA)
            }
        }
    }

    LaunchedEffect(turnoActual, modoRelampago, resultado, contraIA) {
        tiempoRestante = tiempoLimite
        val esTurnoHumano = !contraIA || turnoActual == "X"
        if (modoRelampago && resultado == null && esTurnoHumano) {
            while (tiempoRestante > 0) {
                delay(1000)
                tiempoRestante--
            }
            if (resultado == null) {
                turnoActual = if (turnoActual == "X") "O" else "X"
            }
        }
    }

    // =========================================================================
    // 5. INTERFAZ GRÁFICA PRINCIPAL
    // =========================================================================
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoDegradado)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // --- SECCIÓN A: TÍTULO, SELECTOR DE MODO Y BOTÓN RELÁMPAGO ---
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "TRES EN RAYA",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF0F172A).copy(alpha = 0.7f))
                            .padding(4.dp)
                    ) {
                        PestanaModo(
                            texto = "2 Jugadores",
                            seleccionado = !contraIA,
                            onClick = {
                                if (contraIA) {
                                    contraIA = false
                                    reiniciarTablero()
                                }
                            }
                        )
                        PestanaModo(
                            texto = "Contra IA",
                            seleccionado = contraIA,
                            onClick = {
                                if (!contraIA) {
                                    contraIA = true
                                    reiniciarTablero()
                                }
                            }
                        )
                    }

                    // Botón Modo Relámpago
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (modoRelampago) colorRelampago.copy(alpha = 0.2f)
                                else Color(0xFF0F172A).copy(alpha = 0.7f)
                            )
                            .clickable {
                                modoRelampago = !modoRelampago
                                tiempoRestante = tiempoLimite
                            }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (modoRelampago) "⚡ 5s" else "⚡",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (modoRelampago) colorRelampago else Color(0xFF64748B)
                        )
                    }
                }

                // Selector de dificultad (solo visible contra la IA)
                if (contraIA) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Dificultad.entries.forEach { nivel ->
                            val activo = dificultad == nivel
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(if (activo) colorO.copy(alpha = 0.2f) else Color.Transparent)
                                    .clickable {
                                        if (dificultad != nivel) {
                                            dificultad = nivel
                                            reiniciarTablero()
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = nivel.etiqueta,
                                    fontSize = 12.sp,
                                    fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium,
                                    color = if (activo) colorO else Color(0xFF94A3B8)
                                )
                            }
                        }
                    }
                }
            }

            // --- SECCIÓN B: TARJETA DEL JUGADOR X ---
            TarjetaJugadorDark(
                nombre = if (contraIA) "Tú (X)" else "Jugador X",
                simbolo = "X",
                puntos = puntosX,
                racha = rachaX,
                colorTema = colorX,
                esSuTurno = resultado == null && turnoActual == "X",
                esGanador = resultado == "X",
                textoTurno = "TU TURNO"
            )

            // --- BARRA DE PROGRESO DEL MODO RELÁMPAGO ---
            if (modoRelampago) {
                val progresoAnimado by animateFloatAsState(
                    targetValue = tiempoRestante / tiempoLimite.toFloat(),
                    label = "progresoTiempo"
                )
                val colorBarra = if (tiempoRestante <= 2) Color(0xFFEF4444) else colorRelampago

                Column(
                    modifier = Modifier.fillMaxWidth(0.85f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LinearProgressIndicator(
                        progress = { progresoAnimado },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(50)),
                        color = colorBarra,
                        trackColor = Color(0xFF334155)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "⚡ Tiempo restante: ${tiempoRestante}s",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorBarra
                    )
                }
            }

            // --- SECCIÓN C: TABLERO DE JUEGO 3x3 ---
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = colorSuperficie.copy(alpha = 0.85f)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (fila in 0 until 3) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            for (columna in 0 until 3) {
                                val indice = fila * 3 + columna
                                val simbolo = tablero[indice]
                                val esCasillaGanadora = indice in lineaGanadora

                                val escala by animateFloatAsState(
                                    targetValue = if (simbolo.isNotEmpty()) 1f else 0.5f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "escalaSimbolo"
                                )

                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (esCasillaGanadora) colorGanador.copy(alpha = 0.25f)
                                            else colorCasilla
                                        )
                                        .clickable {
                                            val puedeJugarHumano = !contraIA || turnoActual == "X"
                                            if (simbolo.isEmpty() && resultado == null && puedeJugarHumano) {
                                                realizarJugada(indice)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (simbolo.isNotEmpty()) {
                                        Text(
                                            text = simbolo,
                                            fontSize = 42.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (esCasillaGanadora) colorGanador else if (simbolo == "X") colorX else colorO,
                                            modifier = Modifier.scale(escala)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- SECCIÓN D: TARJETA DEL JUGADOR O / IA ---
            TarjetaJugadorDark(
                nombre = if (contraIA) "IA (${dificultad.etiqueta})" else "Jugador O",
                simbolo = "O",
                puntos = puntosO,
                racha = rachaO,
                colorTema = colorO,
                esSuTurno = resultado == null && turnoActual == "O",
                esGanador = resultado == "O",
                textoTurno = if (contraIA) "PENSANDO..." else "TU TURNO"
            )

            // --- SECCIÓN E: BOTONES INFERIORES DE CONTROL ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (tablero.any { it.isNotEmpty() } && resultado == null) {
                            mostrarDialogoTablero = true
                        } else {
                            reiniciarTablero()
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF334155),
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Reiniciar Tablero", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { mostrarDialogoReinicio = true },
                    modifier = Modifier.height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFF475569)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8))
                ) {
                    Text(text = "🗑️ 0-0", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // =====================================================================
        // 6. CAPA DE CELEBRACIÓN (CONFETI + TARJETA DE RESULTADO)
        // =====================================================================
        if (resultado != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f)),
                contentAlignment = Alignment.Center
            ) {
                if (resultado == "X" || resultado == "O") {
                    EfectoConfeti()
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.82f)
                        .padding(16.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val tituloResultado = when (resultado) {
                            "X" -> "¡Ganó el Jugador X!"
                            "O" -> if (contraIA) "¡Ganó la IA (O)!" else "¡Ganó el Jugador O!"
                            else -> "¡Empate!"
                        }

                        val colorTitulo = when (resultado) {
                            "X" -> colorX
                            "O" -> colorO
                            else -> Color(0xFFCBD5E1)
                        }

                        val rachaGanador = if (resultado == "X") rachaX else if (resultado == "O") rachaO else 0

                        Text(
                            text = if (resultado == "Empate") "🤝" else "🏆",
                            fontSize = 52.sp
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = tituloResultado,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorTitulo,
                            textAlign = TextAlign.Center
                        )

                        if (rachaGanador >= 2) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "🔥 ¡Racha de $rachaGanador victorias!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorRelampago
                            )
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        Button(
                            onClick = { reiniciarTablero() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colorTitulo,
                                contentColor = Color(0xFF0F172A)
                            )
                        ) {
                            Text(
                                text = "Jugar de nuevo",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }

        // =====================================================================
        // 7. DIÁLOGO DE ADVERTENCIA PARA REINICIAR MARCADOR Y RACHAS
        // =====================================================================
        if (mostrarDialogoReinicio) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoReinicio = false },
                containerColor = Color(0xFF1E293B),
                titleContentColor = Color.White,
                textContentColor = Color(0xFFCBD5E1),
                title = {
                    Text(
                        text = "¿Reiniciar marcador?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text("Se borrarán todos los puntajes acumulados y las rachas de victorias actuales. ¿Deseas continuar?")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            reiniciarTablero()
                            puntosX = 0
                            puntosO = 0
                            rachaX = 0
                            rachaO = 0
                            mostrarDialogoReinicio = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                    ) {
                        Text("Sí, reiniciar", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoReinicio = false }) {
                        Text("Cancelar", color = Color(0xFF94A3B8))
                    }
                }
            )
        }

        // =====================================================================
        // 8. DIÁLOGO DE ADVERTENCIA PARA REINICIAR EL TABLERO EN CURSO
        // =====================================================================
        if (mostrarDialogoTablero) {
            AlertDialog(
                onDismissRequest = { mostrarDialogoTablero = false },
                containerColor = Color(0xFF1E293B),
                titleContentColor = Color.White,
                textContentColor = Color(0xFFCBD5E1),
                title = {
                    Text(
                        text = "¿Reiniciar tablero?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text("Hay una partida en curso. Si reinicias el tablero perderás el progreso de esta ronda, pero los puntajes acumulados se conservarán.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            reiniciarTablero()
                            mostrarDialogoTablero = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                    ) {
                        Text(
                            text = "Sí, limpiar",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                    }
                },
                dismissButton = {
                    TextButton(onClick = { mostrarDialogoTablero = false }) {
                        Text("Cancelar", color = Color(0xFF94A3B8))
                    }
                }
            )
        }
    }
}

// =============================================================================
// 9. COMPONENTES REUTILIZABLES DE INTERFAZ
// =============================================================================

@Composable
fun PestanaModo(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (seleccionado) Color(0xFF334155) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            fontSize = 13.sp,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
            color = if (seleccionado) Color.White else Color(0xFF94A3B8)
        )
    }
}

@Composable
fun TarjetaJugadorDark(
    nombre: String,
    simbolo: String,
    puntos: Int,
    racha: Int,
    colorTema: Color,
    esSuTurno: Boolean,
    esGanador: Boolean,
    textoTurno: String
) {
    val activa = esSuTurno || esGanador

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (activa) colorTema.copy(alpha = 0.14f) else Color(0xFF1E293B).copy(alpha = 0.7f)
        ),
        border = if (activa) BorderStroke(2.dp, colorTema) else BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colorTema.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = simbolo,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = colorTema
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = nombre,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        if (racha >= 2) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "🔥 $racha",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFF59E0B)
                                )
                            }
                        }
                    }

                    if (esSuTurno) {
                        Text(
                            text = textoTurno,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = colorTema
                        )
                    } else if (esGanador) {
                        Text(
                            text = "¡GANADOR!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "$puntos",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = colorTema
                )
                Text(
                    text = "PTS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}

// =============================================================================
// 10. ANIMACIÓN DE CONFETI NATIVA CON CANVAS
// =============================================================================

private data class ParticulaConfeti(
    val xInicial: Float,
    val yInicial: Float,
    val velocidadY: Float,
    val color: Color,
    val tamano: Float,
    val rotacionInicial: Float
)

@Composable
fun EfectoConfeti() {
    val colores = listOf(
        Color(0xFF38BDF8), Color(0xFFFB7185), Color(0xFF10B981),
        Color(0xFFF59E0B), Color(0xFFA78BFA), Color(0xFFF472B6)
    )

    val particulas = remember {
        List(70) {
            ParticulaConfeti(
                xInicial = Random.nextFloat(),
                yInicial = Random.nextFloat() * -1f,
                velocidadY = 0.008f + Random.nextFloat() * 0.012f,
                color = colores.random(),
                tamano = 12f + Random.nextFloat() * 14f,
                rotacionInicial = Random.nextFloat() * 360f
            )
        }
    }

    var progreso by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        while (true) {
            progreso += 1f
            delay(16)
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        particulas.forEach { p ->
            val yRelativo = (p.yInicial + progreso * p.velocidadY) % 1.2f
            val x = p.xInicial * size.width
            val y = yRelativo * size.height

            if (y >= 0f && y <= size.height) {
                rotate(degrees = p.rotacionInicial + progreso * 4f, pivot = Offset(x, y)) {
                    drawRect(
                        color = p.color,
                        topLeft = Offset(x, y),
                        size = Size(p.tamano, p.tamano * 0.6f)
                    )
                }
            }
        }
    }
}

// =============================================================================
// 11. EVALUACIÓN DEL TABLERO E INTELIGENCIA ARTIFICIAL (MINIMAX)
// =============================================================================

fun evaluarTablero(tablero: List<String>): Pair<String?, List<Int>> {
    val combinacionesGanadoras = listOf(
        listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
        listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
        listOf(0, 4, 8), listOf(2, 4, 6)
    )

    for (combo in combinacionesGanadoras) {
        val (a, b, c) = combo
        if (tablero[a].isNotEmpty() && tablero[a] == tablero[b] && tablero[a] == tablero[c]) {
            return Pair(tablero[a], combo)
        }
    }

    if (tablero.none { it.isEmpty() }) {
        return Pair("Empate", emptyList())
    }

    return Pair(null, emptyList())
}

fun calcularMovimientoIA(tablero: List<String>, dificultad: Dificultad): Int {
    val vacias = tablero.indices.filter { tablero[it].isEmpty() }
    if (vacias.isEmpty()) return -1

    return when (dificultad) {
        Dificultad.FACIL -> vacias.random()
        Dificultad.MEDIO -> {
            if (Random.nextBoolean()) mejorMovimientoMinimax(tablero) else vacias.random()
        }
        Dificultad.DIFICIL -> mejorMovimientoMinimax(tablero)
    }
}

fun mejorMovimientoMinimax(tablero: List<String>): Int {
    var mejorPuntaje = Int.MIN_VALUE
    var mejorCasilla = -1
    val copia = tablero.toMutableList()

    for (i in copia.indices) {
        if (copia[i].isEmpty()) {
            copia[i] = "O"
            val puntaje = minimax(copia, profundidad = 0, esMaximizando = false)
            copia[i] = ""
            if (puntaje > mejorPuntaje) {
                mejorPuntaje = puntaje
                mejorCasilla = i
            }
        }
    }
    return mejorCasilla
}

fun minimax(tablero: MutableList<String>, profundidad: Int, esMaximizando: Boolean): Int {
    val (resultado, _) = evaluarTablero(tablero)
    when (resultado) {
        "O" -> return 10 - profundidad
        "X" -> return profundidad - 10
        "Empate" -> return 0
    }

    if (esMaximizando) {
        var mejorPuntaje = Int.MIN_VALUE
        for (i in tablero.indices) {
            if (tablero[i].isEmpty()) {
                tablero[i] = "O"
                mejorPuntaje = maxOf(mejorPuntaje, minimax(tablero, profundidad + 1, false))
                tablero[i] = ""
            }
        }
        return mejorPuntaje
    } else {
        var mejorPuntaje = Int.MAX_VALUE
        for (i in tablero.indices) {
            if (tablero[i].isEmpty()) {
                tablero[i] = "X"
                mejorPuntaje = minOf(mejorPuntaje, minimax(tablero, profundidad + 1, true))
                tablero[i] = ""
            }
        }
        return mejorPuntaje
    }
}