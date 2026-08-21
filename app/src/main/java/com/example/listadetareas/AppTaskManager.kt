package com.example.listadetareas

// 1. Interfaz para definir el contrato de operaciones
interface TaskManagerInterface {
    fun addNewTask(title: String, category: String?): Boolean
    fun getTasksByCategory(categoryName: String): List<Task>
}

// 2. Data Class con Null Safety para la categoría
data class Task(
    val id: Int,
    val title: String,
    val category: String?, // Puede ser nulo si el usuario hace una captura rápida
    var isCompleted: Boolean = false
)

// 3. Objeto Singleton (Gestor de Estado)
object AppTaskManager : TaskManagerInterface {
    
    // Colección para almacenar los datos
    private val taskCollection = mutableListOf<Task>()
    private var autoIncrementId = 1

    // Función 1: Parámetros, retorno y manejo de excepciones (try-catch)
    override fun addNewTask(title: String, category: String?): Boolean {
        return try {
            if (title.trim().isEmpty()) {
                throw IllegalArgumentException("Error UX: El título no puede estar vacío.")
            }
            val task = Task(id = autoIncrementId++, title = title, category = category)
            taskCollection.add(task)
            true // Retroalimentación de éxito
        } catch (e: Exception) {
            println("Retroalimentación Visual (Snackbar): ${e.message}")
            false // Retroalimentación de error
        }
    }

    // Función 2: Retorno y uso de función de orden superior (Lambda 'filter')
    override fun getTasksByCategory(categoryName: String): List<Task> {
        // Filtra tareas que coincidan con la categoría y que no estén completadas
        return taskCollection.filter { task -> 
            task.category == categoryName && !task.isCompleted 
        }
    }

    // Función extra para obtener todas las tareas pendientes
    fun getAllPendingTasks(): List<Task> {
        return taskCollection.filter { !it.isCompleted }
    }

    // Función extra: Completar tarea de manera segura
    fun markAsDone(taskId: Int) {
        val taskToUpdate = taskCollection.find { it.id == taskId }
        // Null safety (let) para evitar caídas si la tarea no existe
        taskToUpdate?.let {
            it.isCompleted = true
            println("Animación UX: Tarea '${it.title}' tachada con éxito.")
        } ?: println("Error: Tarea no encontrada.")
    }

    // Función para obtener categorías únicas
    fun getCategories(): List<String> {
        return taskCollection.mapNotNull { it.category }.distinct()
    }
}
