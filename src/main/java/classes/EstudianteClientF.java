package classes;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.charset.StandardCharsets; // Necesario para URLEncoder
import java.lang.reflect.Type;
import java.util.ArrayList;

public class EstudianteClientF {

    private final String apiUrl = "http://localhost/SOAEjemploGrupo2/src/main/java/api/api.php";
    private final Gson gson = new Gson();
    private final HttpClient httpClient = HttpClient.newHttpClient();

    public ArrayList<Estudiante> obtenerTodosLosEstudiantes() {

        // 1. Crear la solicitud GET
        HttpRequest getRequest;
        try {
            getRequest = HttpRequest.newBuilder()
                    .uri(new URI(apiUrl))
                    .GET()
                    .build();
        } catch (Exception e) {
            System.err.println("Error al crear la URI: " + e.getMessage());
            return null;
        }

        // 2. Enviar la solicitud y obtener la respuesta
        try {
            HttpResponse<String> response = httpClient.send(getRequest, BodyHandlers.ofString());

            // 3. Verificar el código de estado HTTP
            if (response.statusCode() == 200) {
                String jsonResponse = response.body();

                // 4. Deserializar la lista de JSON a ArrayList<Estudiante> usando TypeToken
                // Gson necesita este objeto 'Type' para saber que debe convertir el JSON
                // en una lista de objetos Estudiante (ArrayList<Estudiante>).
                Type tipoListaEstudiantes = new TypeToken<ArrayList<Estudiante>>() {
                }.getType();

                // Convertir la cadena JSON a una lista de objetos Java
                ArrayList<Estudiante> estudiantes = gson.fromJson(jsonResponse, tipoListaEstudiantes);
                return estudiantes;

            } else {
                System.err.println("Error HTTP al obtener estudiantes: " + response.statusCode());
                System.err.println("Respuesta del servidor: " + response.body());
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error al enviar o procesar la solicitud GET: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private String construirParametros(Estudiante estudiante) {
        // Se construye la cadena con el formato clave=valor&clave2=valor2
        return "CEDULA=" + estudiante.getCEDULA()
                + "&NOMBRE=" + estudiante.getNOMBRE()
                + "&APELLIDO=" + estudiante.getAPELLIDO()
                + "&DIRECCION=" + estudiante.getDIRECCION()
                + "&TELEFONO=" + estudiante.getTELEFONO();
    }

    public boolean insertarEstudiante(Estudiante estudiante) {

        // 1. Convertir el objeto a formato de formulario
        String formData = construirParametros(estudiante);
        HttpRequest postRequest;
        try {
            postRequest = HttpRequest.newBuilder()
                    .uri(new URI(apiUrl))
                    // 2. Se envía en forma de formulario
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    // 3. Se envía la cadena del formulario
                    .POST(BodyPublishers.ofString(formData))
                    .build();

        } catch (Exception e) {
            System.err.println("Error al crear la solicitud: " + e.getMessage());
            e.printStackTrace();
            return false;
        }

        try {
            HttpResponse<String> postResponse = httpClient.send(postRequest, BodyHandlers.ofString());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private String construirConsulta(String parametros) {
        return apiUrl + "?" + parametros;
    }

    public boolean actualizarEstudiante(Estudiante estudiante) {
        try {
            // 1. Crear la cadena de parámetros
            String fullUrl = construirConsulta(construirParametros(estudiante));
            // 2. Crear la solicitud PUT (se envía un cuerpo vacío ya que los datos van en la URL)
            HttpRequest putRequest = HttpRequest.newBuilder()
                    .uri(new URI(fullUrl))
                    .PUT(BodyPublishers.noBody()) // Usamos noBody() porque los datos van en la URL
                    .build();
            // 3. Enviar la solicitud
            HttpResponse<String> response = httpClient.send(putRequest, BodyHandlers.ofString());
            return true;

        } catch (Exception e) {
            System.err.println("Error al actualizar el estudiante: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean eliminarEstudiante(String cedula) {
        try {
            // 1. Crear la cadena de parámetro
            String fullUrl = construirConsulta(
                    "CEDULA=" + URLEncoder.encode(cedula, StandardCharsets.UTF_8)
            );
            // 2. Crear la solicitud DELETE
            HttpRequest deleteRequest = HttpRequest.newBuilder()
                    .uri(new URI(fullUrl))
                    .DELETE()
                    .build();
            // 3. Enviar la solicitud
            HttpResponse<String> response = httpClient.send(deleteRequest, BodyHandlers.ofString());

            return true;

        } catch (Exception e) {
            System.err.println("Error al eliminar el estudiante: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
