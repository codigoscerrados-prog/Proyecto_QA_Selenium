package pe.idat.qa;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Servidor HTTP de la tienda de practica. No se conecta a pagos ni correos reales.
 * El puerto 0 asigna uno libre y evita conflictos al ejecutar las pruebas.
 */
public final class DemoServer implements AutoCloseable {
    private final HttpServer server;

    public DemoServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", this::serve);
        server.setExecutor(Executors.newCachedThreadPool(r -> {
            Thread t = new Thread(r, "qa-demo-http");
            t.setDaemon(true);
            return t;
        }));
    }

    private void serve(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String resource = switch (path) {
            case "/", "/index.html" -> "/web/index.html";
            case "/styles.css" -> "/web/styles.css";
            case "/app.js" -> "/web/app.js";
            default -> null;
        };
        if (resource == null) {
            byte[] notFound = "404 Recurso no encontrado".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(404, notFound.length);
            try (var out = exchange.getResponseBody()) { out.write(notFound); }
            return;
        }
        String type = resource.endsWith(".css") ? "text/css; charset=utf-8"
            : resource.endsWith(".js") ? "text/javascript; charset=utf-8"
            : "text/html; charset=utf-8";
        byte[] body;
        try (InputStream in = DemoServer.class.getResourceAsStream(resource)) {
            if (in == null) throw new IOException("Falta el recurso " + resource);
            body = in.readAllBytes();
        }
        exchange.getResponseHeaders().set("Content-Type", type);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, body.length);
        try (var out = exchange.getResponseBody()) { out.write(body); }
    }

    public void start() { server.start(); }
    public int port() { return server.getAddress().getPort(); }
    public String baseUrl() { return "http://127.0.0.1:" + port() + "/"; }
    @Override public void close() { server.stop(0); }

    public static void main(String[] args) throws Exception {
        int port = Integer.getInteger("qa.port", 8765);
        try (DemoServer demo = new DemoServer(port)) {
            demo.start();
            System.out.println("Tienda de prueba: " + demo.baseUrl());
            System.out.println("Presione Ctrl+C para detener el servidor.");
            Thread.currentThread().join();
        }
    }
}
