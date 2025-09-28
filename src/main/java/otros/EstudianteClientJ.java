package otros;

import classes.Estudiante;
import com.google.gson.Gson;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

public class EstudianteClientJ {

    String apiUrl = "http://localhost/DeberSOA01/controllers/api.php";
    Gson gson = new Gson();

    public HttpRequest crearSolicitudPost(Estudiante estudiante) {
        String jsonRequest = gson.toJson(estudiante);
        try {
            HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(new URI(apiUrl))
                // ¡ESTA LÍNEA ES CRUCIAL!
                .header("Content-Type", "application/json") 
                .POST(BodyPublishers.ofString(jsonRequest))
                .build();
            return postRequest;
        } catch (Exception e) {
            System.err.println("Error: La URL de la API es inválida: " + apiUrl);
            e.printStackTrace();
            return null;
        }
    }

    public String enviarSolicitudPost(HttpRequest postRequest) {
        try {
            HttpClient httpClient = HttpClient.newHttpClient();
            HttpResponse<String> postResponse = httpClient.send(postRequest, BodyHandlers.ofString());
            return postResponse.body();
        } catch (Exception e) {
            
        }
        return null;
    }
    
}