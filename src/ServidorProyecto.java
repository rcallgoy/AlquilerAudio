import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.Executors;

public class ServidorProyecto {
    private static final Map<String, Integer> DATOS = Map.of(
            "SHURE", 6, "SENNHEISER", 2);

    public static void main(String[] args) throws IOException {
        HttpServer servidor = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 5053), 0);
        servidor.createContext("/consulta", ServidorProyecto::consultar);
        servidor.setExecutor(Executors.newFixedThreadPool(2));
        servidor.start();
        System.out.println("Servidor activo en puerto 5053. Pulsa Stop para detenerlo.");
    }

    private static void consultar(HttpExchange intercambio) throws IOException {
        if (!"GET".equals(intercambio.getRequestMethod())) {
            intercambio.getResponseHeaders().set("Allow", "GET");
            responder(intercambio, 405, "Solo se admite GET");
            return;
        }
        String consulta = intercambio.getRequestURI().getRawQuery();
        if (consulta == null || !consulta.matches("codigo=[A-Z]{1,20}")) {
            responder(intercambio, 400, "Usa ?codigo=CODIGO en mayúsculas");
            return;
        }
        String codigo = consulta.substring("codigo=".length());
        Integer cantidad = DATOS.get(codigo);
        System.out.println("Código " + codigo + " | PID "
                + ProcessHandle.current().pid() + " | hilo "
                + Thread.currentThread().getName());
        if (cantidad == null) {
            responder(intercambio, 404, "Código no registrado: " + codigo);
        } else {
            responder(intercambio, 200, codigo + " | disponibles: " + cantidad);
        }
    }

    private static void responder(HttpExchange intercambio, int estado,
                                  String mensaje) throws IOException {
        byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set(
                "Content-Type", "text/plain; charset=UTF-8");
        intercambio.sendResponseHeaders(estado, datos.length);
        try (var salida = intercambio.getResponseBody()) {
            salida.write(datos);
        }
    }
}