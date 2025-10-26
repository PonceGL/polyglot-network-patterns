// 1. Definimos las interfaces para tipar la respuesta de la API
// Nos enfocamos solo en los datos que nos interesan para este ejemplo
interface UserName {
  first: string;
  last: string;
}

interface User {
  name: UserName;
  email: string;
}

// La API devuelve un objeto con una llave 'results' que es un array
interface ApiResponse {
  results: User[];
}

// 2. Definimos la URL de la API
const API_URL = "https://randomuser.me/api/";

/**
 * Función principal asíncrona para obtener un usuario aleatorio.
 */
async function fetchRandomUser(): Promise<void> {
  console.log("Iniciando petición a RandomUser...");

  try {
    // 3. Usamos fetch (nativo en Node.js 18+) con await
    const response = await fetch(API_URL);

    // 4. Verificamos si la respuesta HTTP fue exitosa (status 200-299)
    // fetch() no lanza un error por respuestas 4xx/5xx, debemos hacerlo manualmente.
    if (!response.ok) {
      throw new Error(`Error HTTP: ${response.status} ${response.statusText}`);
    }

    // 5. Parseamos la respuesta JSON y la tipamos con nuestra interfaz
    const data = (await response.json()) as ApiResponse;

    // 6. Mostramos los datos en la terminal
    if (data.results[0]) {
      const user = data.results[0];
      console.log("--- Usuario Obtenido ---");
      console.log(`Nombre: ${user.name.first} ${user.name.last}`);
      console.log(`Email: ${user.email}`);
      console.log("------------------------");
    }
  } catch (error) {
    // 7. Manejamos cualquier error (de red, de parseo, o el 'throw' manual)
    console.error("Error durante la petición fetch:", error);
  }
}

// 8. Llamamos a la función
fetchRandomUser();
