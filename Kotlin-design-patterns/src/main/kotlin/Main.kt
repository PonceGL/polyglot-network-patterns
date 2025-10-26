package org.example

// Imports de Kotlinx (para JSON)
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.SerializationException

// Imports de Kotlin (para Coroutines)
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

// Imports Nativos de Java (para Red y Streams)
import java.net.HttpURLConnection
import java.net.URL
import java.net.MalformedURLException

// --- 1. Definición de Modelos de Datos (Usando @Serializable) ---
// 'data class' es el equivalente de Kotlin a un 'struct' de Swift.
// '@Serializable' le dice a la librería que genere el código de parseo.
@Serializable
data class ApiResponse(
    val results: List<User>
)

@Serializable
data class User(
    val name: UserName,
    val email: String
)

@Serializable
data class UserName(
    val first: String,
    val last: String
)

// --- 2. Definición de Errores (Como en Swift) ---
// 'sealed class' es perfecta para definir un set cerrado de errores.
sealed class NetworkError(message: String) : Exception(message) {
    object InvalidURL : NetworkError("URL Inválida")
    object BadServerResponse : NetworkError("Respuesta no exitosa del servidor")
    object ParsingFailed : NetworkError("Fallo al parsear la respuesta JSON")
    class Unknown(message: String) : NetworkError(message)
}

// --- 3. La Función Asíncrona (suspend fun) ---

const val API_URL = "https://randomuser.me/api/"

// 'suspend' es la palabra clave de Kotlin para 'async'
suspend fun fetchRandomUser(): User {
    println("Iniciando petición en Kotlin...")

    // 'withContext(Dispatchers.IO)' es la forma idiomática de mover
    // trabajo BLOQUEANTE (como HttpURLConnection) a un hilo de fondo.
    return withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            // 1. Crear URL y Conexión
            val url = URL(API_URL) // Esto puede lanzar MalformedURLException
            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET" // Configuración manual

            // 2. Verificar la respuesta
            val responseCode = connection.responseCode
            if (responseCode !in 200..299) {
                throw NetworkError.BadServerResponse
            }

            // 3. Lectura manual del Stream (La parte "nativa" y verbosa)
            // Esto es lo que OkHttp/Ktor/Retrofit nos ahorran.
            val jsonString = connection.inputStream.bufferedReader().readText()

            // 4. Decodificar el JSON
            // Configuramos el parser para que ignore llaves que no mapeamos
            val jsonParser = Json { ignoreUnknownKeys = true }
            val apiResponse = jsonParser.decodeFromString<ApiResponse>(jsonString)

            // 5. Retornar el usuario
            // 'firstOrNull()' es el '.first?' de Swift.
            // El operador '?:' (Elvis) es como el '??' de TS o '??' de Swift.
            apiResponse.results.firstOrNull() ?: throw NetworkError.ParsingFailed

        } catch (e: MalformedURLException) {
            throw NetworkError.InvalidURL
        } catch (e: SerializationException) {
            throw NetworkError.ParsingFailed
        } catch (e: Exception) {
            // Relanzar nuestros errores o envolver desconocidos
            if (e is NetworkError) throw e
            throw NetworkError.Unknown(e.message ?: "Error desconocido")
        } finally {
            // 6. ¡Muy importante! Cerrar la conexión manualmente.
            connection?.disconnect()
        }
    }
}

// --- 4. Ejecución de la Función ---
fun main() {
    // 'runBlocking' es un "arrancador" de coroutines.
    // Bloquea el hilo 'main' hasta que la corrutina termine.
    // Es el equivalente a 'Task { ... }' + 'PlaygroundPage.current.finishExecution()'
    runBlocking {
        try {
            val user = fetchRandomUser()

            // 7. Mostramos los datos
            println("--- Usuario Obtenido (Kotlin) ---")
            println("Nombre: ${user.name.first} ${user.name.last}")
            println("Email: ${user.email}")
            println("---------------------------------")

        } catch (e: NetworkError) {
            // 8. Manejo de errores
            println("Error durante la petición (Kotlin): ${e.message}")
        } catch (e: Exception) {
            println("Error inesperado (Kotlin): ${e.message}")
        }
    }
}