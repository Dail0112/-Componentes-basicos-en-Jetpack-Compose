package ni.edu.uam.practicajetpackcompose

import android.os.Bundle
import android.graphics.Color.HSVToColor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// 1. Modelo de Datos
data class ColorItem(
    val name: String,
    val hex: String,
    val rgb: String,
    val colorValue: Color,
    var isFavorite: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFFDF2F2)) {
                    ColorPaletteApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPaletteApp() {
    val colorList = remember { mutableStateListOf<ColorItem>() }
    var textFieldValue by remember { mutableStateOf("") }
    val burgundy = Color(0xFF6C0820)
    val cherryPink = Color(0xFFF2AEBC)

    // Estado del color seleccionado en el selector visual
    var selectedColor by remember { mutableStateOf(burgundy) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = burgundy, titleContentColor = Color.White),
                title = {
                    Column {
                        Text("Paleta de Colores", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text("Explora y guarda tus colores favoritos", fontSize = 13.sp, color = Color.White.copy(0.8f))
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Favorite, contentDescription = null, tint = Color.White)
                    }
                }
            )
        },
        bottomBar = { BottomNavigationBar(burgundy) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // IMAGEN DE CABECERA (Detalle corregido)
            Card(
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(4.dp),
                modifier = Modifier.fillMaxWidth().height(150.dp)
            ) {
                Image(
                    // REEMPLAZA 'cabecera_flores' con el nombre de tu archivo en res/drawable
                    painter = painterResource(id = R.drawable.cabecera_flores),
                    contentDescription = "Imagen de cabecera",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECCIÓN AGREGAR COLOR
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.7f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, cherryPink.copy(alpha = 0.5f))
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Flare, contentDescription = null, tint = burgundy, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Agrega un color favorito", color = burgundy, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Barra de selección visual
                    HuePicker(onColorSelected = { selectedColor = it }, modifier = Modifier.fillMaxWidth().height(35.dp))

                    Spacer(modifier = Modifier.height(16.dp))

                    // Fila de Vista Previa y Nombre
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(selectedColor)
                                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        )

                        Spacer(Modifier.width(12.dp))

                        TextField(
                            value = textFieldValue,
                            onValueChange = { textFieldValue = it },
                            placeholder = { Text("Escribe el nombre del color") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedIndicatorColor = cherryPink,
                                unfocusedIndicatorColor = Color.Transparent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Botones de Acción
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (textFieldValue.isNotBlank()) {
                                    val hex = "#" + Integer.toHexString(selectedColor.toArgb()).uppercase().substring(2)
                                    val rgb = "${(selectedColor.red * 255).toInt()}, ${(selectedColor.green * 255).toInt()}, ${(selectedColor.blue * 255).toInt()}"
                                    colorList.add(ColorItem(textFieldValue.uppercase(), hex, rgb, selectedColor))
                                    textFieldValue = ""
                                }
                            },
                            modifier = Modifier.weight(1.2f),
                            colors = ButtonDefaults.buttonColors(containerColor = cherryPink),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, tint = burgundy)
                            Text(" AGREGAR", color = burgundy, fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = { colorList.removeAll { !it.isFavorite } },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, cherryPink)
                        ) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp), tint = burgundy)
                            Spacer(Modifier.width(4.dp))
                            Text("LIMPIAR", color = burgundy, fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // LISTA DE COLORES GUARDADOS
            if (colorList.isNotEmpty()) {
                Text("Colores guardados", color = burgundy, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(12.dp))

                colorList.forEachIndexed { index, item ->
                    ColorRow(
                        item = item,
                        onFavoriteToggle = { colorList[index] = item.copy(isFavorite = !item.isFavorite) },
                        onDelete = { colorList.removeAt(index) }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun ColorRow(item: ColorItem, onFavoriteToggle: () -> Unit, onDelete: () -> Unit) {
    val burgundy = Color(0xFF6C0820)
    Card(
        colors = CardDefaults.cardColors(containerColor = item.colorValue.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(55.dp).clip(RoundedCornerShape(6.dp)).background(item.colorValue))
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, fontWeight = FontWeight.Bold, color = burgundy, fontSize = 14.sp)
                Text("HEX ${item.hex}", fontSize = 11.sp, color = Color.Gray)
                Text("RGB ${item.rgb}", fontSize = 11.sp, color = Color.Gray)
            }
            IconButton(onClick = onFavoriteToggle) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    tint = if (item.isFavorite) burgundy else Color.Gray
                )
            }
            IconButton(onClick = onDelete, enabled = !item.isFavorite) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = null,
                    tint = if (item.isFavorite) Color.LightGray else burgundy
                )
            }
        }
    }
}

@Composable
fun HuePicker(onColorSelected: (Color) -> Unit, modifier: Modifier = Modifier) {
    val hueColors = listOf(Color.Red, Color.Yellow, Color.Green, Color.Cyan, Color.Blue, Color.Magenta, Color.Red)
    var offsetX by remember { mutableStateOf(0f) }
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    offsetX = (offsetX + dragAmount.x).coerceIn(0f, size.width.toFloat())
                    val hue = (offsetX / size.width) * 360f
                    onColorSelected(Color(HSVToColor(floatArrayOf(hue, 1f, 1f))))
                }
            }
    ) {
        drawRect(brush = Brush.linearGradient(colors = hueColors), size = size)
        drawCircle(color = Color.White, radius = 8.dp.toPx(), center = Offset(offsetX, size.height / 2), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
    }
}

@Composable
fun BottomNavigationBar(burgundy: Color) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(icon = { Icon(Icons.Default.Home, null) }, label = { Text("Inicio") }, selected = true, onClick = {})
        NavigationBarItem(icon = { Icon(Icons.Default.BookmarkBorder, null) }, label = { Text("Guardados") }, selected = false, onClick = {})
        NavigationBarItem(icon = { Icon(Icons.Default.Settings, null) }, label = { Text("Ajustes") }, selected = false, onClick = {})
    }
}