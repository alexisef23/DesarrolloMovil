package com.example.listadetareas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.listadetareas.ui.theme.ListaDeTareasTheme
import kotlinx.coroutines.launch

// Paleta de colores refinada para mejor contraste y armonía
val SoftCream = Color(0xFFF9F7F2) // Beige mucho más limpio y elegante
val DeepNavy = Color(0xFF1E293B)  // Azul marino para textos (Slate 800)
val ActionBlue = Color(0xFF1D4ED8) // Azul primario para acciones
val BorderGray = Color(0xFFE2E8F0) // Gris suave para bordes y sutileza

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Datos iniciales de prueba
        AppTaskManager.addNewTask("Entregar Práctica 4 de UX", "Universidad")
        AppTaskManager.addNewTask("Hacer el súper", "Personal")

        enableEdgeToEdge()
        setContent {
            ListaDeTareasTheme {
                TaskApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskApp() {
    var pendingTasks by remember { mutableStateOf(AppTaskManager.getAllPendingTasks()) }
    var selectedCategory by remember { mutableStateOf("Todas") }
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    val categories = listOf("Todas") + AppTaskManager.getCategories()
    
    val filteredTasks = if (selectedCategory == "Todas") {
        AppTaskManager.getAllPendingTasks()
    } else {
        AppTaskManager.getTasksByCategory(selectedCategory)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            HeaderSection()
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showBottomSheet = true },
                containerColor = ActionBlue,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar Tarea", modifier = Modifier.size(32.dp))
            }
        },
        containerColor = SoftCream
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            
            // Filtros (Chips) con mejor visibilidad
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = category },
                        label = { 
                            Text(
                                text = category,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ) 
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = Color.White,
                            labelColor = DeepNavy,
                            selectedContainerColor = ActionBlue,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = if (isSelected) Color.Transparent else BorderGray,
                            borderWidth = 1.dp
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de Tareas
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(filteredTasks) { task ->
                    TaskCard(
                        task = task,
                        onComplete = {
                            AppTaskManager.markAsDone(task.id)
                            pendingTasks = AppTaskManager.getAllPendingTasks()
                        }
                    )
                }
            }
        }

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = { showBottomSheet = false },
                sheetState = sheetState,
                containerColor = Color.White,
                tonalElevation = 8.dp
            ) {
                AddTaskBottomSheetContent(
                    onTaskAdded = {
                        pendingTasks = AppTaskManager.getAllPendingTasks()
                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                            if (!sheetState.isVisible) {
                                showBottomSheet = false
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun HeaderSection() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ActionBlue
    ) {
        // Añadimos un degradado sutil para dar profundidad
        Box(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ActionBlue, Color(0xFF1E40AF))
                    )
                )
                .padding(top = 60.dp, bottom = 32.dp, start = 24.dp, end = 24.dp)
        ) {
            Text(
                text = "Tus tareas de hoy",
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(task: Task, onComplete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox táctil y visualmente claro
            Surface(
                onClick = onComplete,
                modifier = Modifier
                    .size(32.dp)
                    .border(2.dp, ActionBlue.copy(alpha = 0.5f), CircleShape),
                shape = CircleShape,
                color = Color.Transparent
            ) {
                // Espacio para la acción
            }
            
            Spacer(modifier = Modifier.width(20.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    color = DeepNavy,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 24.sp
                )
                if (!task.category.isNullOrBlank()) {
                    Text(
                        text = task.category,
                        color = ActionBlue,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddTaskBottomSheetContent(onTaskAdded: () -> Unit) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 32.dp)
            .fillMaxWidth()
    ) {
        Text(
            text = "Crear nueva tarea",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = DeepNavy
        )
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(text = "Nombre de la tarea", style = MaterialTheme.typography.labelLarge, color = DeepNavy.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("¿Qué tienes pendiente?") },
            shape = RoundedCornerShape(16.dp)
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        Text(text = "Categoría", style = MaterialTheme.typography.labelLarge, color = DeepNavy.copy(alpha = 0.7f))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("ej. Universidad, Hogar") },
            shape = RoundedCornerShape(16.dp)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = {
                val cat = if (category.isBlank()) null else category
                if (AppTaskManager.addNewTask(title, cat)) {
                    onTaskAdded()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ActionBlue),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Guardar Tarea", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TaskPreview() {
    ListaDeTareasTheme {
        TaskApp()
    }
}
