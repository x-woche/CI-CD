import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.Headers;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.io.OutputStream;
import java.io.InputStream;
import java.time.Instant;
import java.util.concurrent.Executors;

public class Server {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        server.createContext("/", Server::handleRoot);
        server.createContext("/health", Server::handleHealth);
        server.createContext("/ping", Server::handlePing);
        server.createContext("/echo", Server::handleEcho);

        server.setExecutor(Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors() * 2)));
        server.start();

        System.out.println("HTTP server läuft auf Port " + port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Beende Server...");
            server.stop(0);
        }));
    }

    private static void handleRoot(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange, "GET");
            return;
        }
        String response =
            "Java HTTP Server\n" +
            "Routen:\n" +
            "GET  /          -> diese Seite\n" +
            "GET  /health    -> OK\n" +
            "GET  /ping      -> pong\n" +
            "POST /echo      -> gibt Request-Body zurück\n";
        sendText(exchange, 200, response);
    }

    private static void handleHealth(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange, "GET");
            return;
        }
        sendText(exchange, 200, "OK");
    }

    private static void handlePing(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            methodNotAllowed(exchange, "GET");
            return;
        }
        String response = "pong " + Instant.now() + "\n";
        sendText(exchange, 200, response);
    }

    private static void handleEcho(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod().toUpperCase();
        if ("OPTIONS".equals(method)) {
            // Kleines CORS/Preflight-Handling
            Headers h = exchange.getResponseHeaders();
            h.add("Access-Control-Allow-Origin", "*");
            h.add("Access-Control-Allow-Methods", "POST, OPTIONS");
            h.add("Access-Control-Allow-Headers", "Content-Type");
            h.add("Allow", "POST, OPTIONS");
            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }
        if (!"POST".equals(method)) {
            methodNotAllowed(exchange, "POST, OPTIONS");
            return;
        }

        byte[] body = readAll(exchange.getRequestBody());
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null || contentType.isBlank()) {
            contentType = "text/plain; charset=utf-8";
        }

        Headers resp = exchange.getResponseHeaders();
        resp.add("Content-Type", contentType);
        resp.add("Access-Control-Allow-Origin", "*");
        resp.add("Vary", "Origin");

        int status = 200;
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }

    private static void methodNotAllowed(HttpExchange exchange, String allow) throws IOException {
        exchange.getResponseHeaders().add("Allow", allow);
        exchange.sendResponseHeaders(405, -1);
        exchange.close();
    }

    private static void sendText(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        Headers h = exchange.getResponseHeaders();
        h.add("Content-Type", "text/plain; charset=utf-8");
        h.add("Access-Control-Allow-Origin", "*");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static byte[] readAll(InputStream is) throws IOException {
        byte[] buf = new byte[8192];
        int r;
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        while ((r = is.read(buf)) != -1) {
            out.write(buf, 0, r);
        }
        return out.toByteArray();
    }
}