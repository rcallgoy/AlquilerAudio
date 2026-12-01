import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ClienteProyecto {
    public static void main(String[] args) throws InterruptedException {
        Thread primero = new Thread(() -> consultar("SHURE"), "Cliente-1");
        Thread segundo = new Thread(() -> consultar("SENNHEISER"), "Cliente-2");
        primero.start();
        segundo.start();
        primero.join();
        segundo.join();
        System.out.println("Consultas terminadas.");
    }

    private static void consultar(String codigo) {
        String direccion = "http://127.0.0.1:5053/consulta?codigo=" + codigo;
        HttpRequest solicitud = HttpRequest.newBuilder(
                URI.create(direccion)).GET().build();
        try {
            HttpResponse<String> respuesta = HttpClient.newHttpClient().send(
                    solicitud, HttpResponse.BodyHandlers.ofString());
            System.out.println(codigo + " | HTTP " + respuesta.statusCode()
                    + " | " + respuesta.body());
        } catch (IOException e) {
            System.out.println(codigo + " | Servidor no disponible: "
                    + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(codigo + " | Consulta interrumpida");
        }
    }
}