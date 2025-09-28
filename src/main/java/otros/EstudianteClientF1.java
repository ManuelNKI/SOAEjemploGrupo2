package otros;

import classes.Estudiante;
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

public class EstudianteClientF1 {

    private final String apiUrl = "http://localhost/SOAEjemploGrupo2/src/main/java/api/api.php";
    private final Gson gson = new Gson();
    HttpClient httpClient = HttpClient.newHttpClient();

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

                // 4. Deserializar la lista de JSON a List<Estudiante> usando TypeToken
                // Gson necesita este objeto 'Type' para saber que debe convertir el JSON
                // en una lista de objetos Estudiante (List<Estudiante>).
                Type tipoListaEstudiantes = new TypeToken<ArrayList<Estudiante>>() {
                }.getType();

                // Convertir la cadena JSON a una lista de objetos Java
                return gson.fromJson(jsonResponse, tipoListaEstudiantes);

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

    private String buildFormData(Estudiante estudiante) {

        // Es esencial usar URLEncoder.encode para manejar espacios y caracteres especiales
        String cedula = URLEncoder.encode(estudiante.getCEDULA(), StandardCharsets.UTF_8);
        String nombre = URLEncoder.encode(estudiante.getNOMBRE(), StandardCharsets.UTF_8);
        String apellido = URLEncoder.encode(estudiante.getAPELLIDO(), StandardCharsets.UTF_8);
        String direccion = URLEncoder.encode(estudiante.getDIRECCION(), StandardCharsets.UTF_8);
        String telefono = URLEncoder.encode(estudiante.getTELEFONO(), StandardCharsets.UTF_8);

        // Se construye la cadena con el formato clave=valor&clave2=valor2
        return "CEDULA=" + cedula
                + "&NOMBRE=" + nombre
                + "&APELLIDO=" + apellido
                + "&DIRECCION=" + direccion
                + "&TELEFONO=" + telefono;
    }

    public boolean insertarEstudiante(Estudiante estudiante) {

        // 1. Convertir el objeto a formato de formulario
        String formData = buildFormData(estudiante);
        HttpRequest postRequest;
        try {
            postRequest = HttpRequest.newBuilder()
                    .uri(new URI(apiUrl))
                    // 2. CAMBIAR EL HEADER A URL-ENCODED (Formulario)
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    // 3. ENVIAR LA CADENA DE FORMULARIO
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

    private String buildQueryString(String params) {
        // En este caso, simplemente añadimos los parámetros a la URL base
        return apiUrl + "?" + params;
    }

    public boolean actualizarEstudiante(Estudiante estudiante) {
        try {
            // 1. Crear la cadena de parámetros URL-Encoded (similar al buildFormData anterior)
            String params = String.format(
                    "CEDULA=%s&NOMBRE=%s&APELLIDO=%s&DIRECCION=%s&TELEFONO=%s",
                    URLEncoder.encode(estudiante.getCEDULA(), StandardCharsets.UTF_8),
                    URLEncoder.encode(estudiante.getNOMBRE(), StandardCharsets.UTF_8),
                    URLEncoder.encode(estudiante.getAPELLIDO(), StandardCharsets.UTF_8),
                    URLEncoder.encode(estudiante.getDIRECCION(), StandardCharsets.UTF_8),
                    URLEncoder.encode(estudiante.getTELEFONO(), StandardCharsets.UTF_8)
            );

            String fullUrl = buildQueryString(params); // Construye la URL con ?CEDULA=...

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
            // 1. Crear la cadena de parámetro para DELETE
            String params = "CEDULA=" + URLEncoder.encode(cedula, StandardCharsets.UTF_8);
            String fullUrl = buildQueryString(params); // Construye la URL con ?CEDULA=...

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
