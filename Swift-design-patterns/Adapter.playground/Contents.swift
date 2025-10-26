import Foundation  // Necesitamos Foundation para URLSession, URL, JSONDecoder, etc.
import PlaygroundSupport

// --- 1. Definición de Modelos de Datos (Usando Codable) ---
// Swift usa 'structs' para esto. El protocolo 'Codable' permite
// decodificar (JSON -> Struct) y codificar (Struct -> JSON) automáticamente.

// La respuesta raíz que contiene 'results'
struct ApiResponse: Codable {
    let results: [User]
}

// El objeto 'User' dentro de 'results'
// Solo mapeamos los campos que nos interesan. Codable ignora el resto.
struct User: Codable {
    let name: UserName
    let email: String
    // 'gender', 'location', 'login', etc., son ignorados automáticamente.
}

// El objeto anidado 'name'
struct UserName: Codable {
    let first: String
    let last: String
    // 'title' es ignorado.
}

enum NetworkError: Error {
    case invalidURL
    case badServerResponse
    case parsingFailed
    // Puedes añadir más (ej. 'requestTimedOut')
}

// --- 2. La Función Asíncrona ---

let API_URL = "https://randomuser.me/api/"

// Definimos una función asíncrona que 'lanza' (throws) errores
func fetchRandomUser() async throws -> User {
    print("Iniciando petición en Swift...")

    // 1. Crear el objeto URL. Swift requiere un 'guard' por si la URL es inválida.
    guard let url = URL(string: API_URL) else {
        throw NetworkError.invalidURL
    }

    // 2. Usamos URLSession con 'await' para obtener (data, response).
    // Esto reemplaza a los antiguos 'completion handlers' (callbacks).
    // 'try' es necesario porque la función 'data(from:)' puede lanzar un error (ej. sin red).
    let (data, response) = try await URLSession.shared.data(from: url)

    // 3. Verificamos la respuesta HTTP (similar a 'response.ok' en JS)
    // Nos aseguramos de que 'response' sea una respuesta HTTP y que el código sea 200.
    guard let httpResponse = response as? HTTPURLResponse,
        (200...299).contains(httpResponse.statusCode)
    else {
        throw NetworkError.badServerResponse
    }

    // 4. Decodificamos el JSON
    // Creamos un decodificador y le pedimos que transforme 'data' en nuestra 'ApiResponse'
    let decoder = JSONDecoder()
    guard let apiResponse = try? decoder.decode(ApiResponse.self, from: data),
        let user = apiResponse.results.first
    else {
        // Nota: Usé 'try?' para que la decodificación falle silenciosamente
        // si el JSON no coincide, y así poder lanzar nuestro error personalizado.
        throw NetworkError.parsingFailed
    }

    return user
}

// 2. Le decimos al Playground que necesita continuar ejecutándose
//    incluso después de que el código principal termine,
//    para esperar a nuestra tarea asincrónica.
PlaygroundPage.current.needsIndefiniteExecution = true

// --- 3. Ejecución de la Función ---

// Para llamar a una función 'async' desde un contexto síncrono (como el Playground),
// usamos un 'Task'. Esto es el equivalente a la llamada 'fetchRandomUser()' en TS.
Task {
    do {
        // 'await' espera el resultado de nuestra función asíncrona
        let user = try await fetchRandomUser()

        // 7. Mostramos los datos en la terminal
        print("--- Usuario Obtenido (Swift) ---")
        print("Nombre: \(user.name.first) \(user.name.last)")
        print("Email: \(user.email)")
        print("--------------------------------")

    } catch {
        // 8. Manejo de errores
        // 'catch' captura cualquier 'throw' de nuestra función (red, parseo, etc.)
        print(
            "Error durante la petición (Swift): \(error.localizedDescription)"
        )
    }

    // 4. ¡Aquí está la magia!
    // Una vez que el 'do-catch' termina (sea con éxito o error),
    // le decimos al Playground: "Ahora sí, ya puedes parar."
    PlaygroundPage.current.finishExecution()
}
