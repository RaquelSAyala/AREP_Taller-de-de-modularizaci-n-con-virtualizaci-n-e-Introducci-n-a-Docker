package co.edu.escuelaing.sparkdockerdemolive.framework;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;

public class HttpServer {
    private static HttpServer instance;
    private boolean running = false;
    private ExecutorService threadPool = Executors.newFixedThreadPool(10);

    private HttpServer() {
    }

    public static HttpServer getInstance() {
        if (instance == null) {
            instance = new HttpServer();
        }
        return instance;
    }

    public void start() {
        if (running)
            return;
        running = true;

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Shutting down gracefully...");
            stop();
        }));

        new Thread(() -> {
            try (ServerSocket serverSocket = new ServerSocket(4567)) {
                System.out.println("Servidor escuchando en el puerto 4567...");
                while (running) {
                    Socket clientSocket = serverSocket.accept();
                    threadPool.submit(() -> handleRequest(clientSocket));
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    public void stop() {
        running = false;
        threadPool.shutdown();
        try {
            if (!threadPool.awaitTermination(5, TimeUnit.SECONDS)) {
                threadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            threadPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void handleRequest(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                OutputStream out = clientSocket.getOutputStream()) {

            String line = in.readLine();
            if (line == null)
                return;

            String[] requestParts = line.split(" ");
            if (requestParts.length < 2)
                return;

            String method = requestParts[0];
            String fullPath = requestParts[1];

            if (method.equals("GET")) {
                processGetRequest(fullPath, out);
            }

        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void processGetRequest(String fullPath, OutputStream out) throws IOException {
        String path = fullPath.split("\\?")[0];
        Map<String, String> queryParams = parseQuery(fullPath);

        WebFramework framework = WebFramework.getInstance();
        if (framework.getRoutes().containsKey(path)) {
            Route route = framework.getRoutes().get(path);
            Request req = new Request(queryParams);
            Response res = new Response();
            String result = route.apply(req, res);
            sendResponse(out, 200, res.getContentType(), result.getBytes());
        } else {
            serveStaticFile(path, out);
        }
    }

    private Map<String, String> parseQuery(String fullPath) {
        Map<String, String> params = new HashMap<>();
        if (fullPath.contains("?")) {
            String query = fullPath.split("\\?")[1];
            for (String param : query.split("&")) {
                String[] pair = param.split("=");
                try {
                    String key = URLDecoder.decode(pair[0], StandardCharsets.UTF_8.name());
                    String value = "";
                    if (pair.length > 1) {
                        value = URLDecoder.decode(pair[1], StandardCharsets.UTF_8.name());
                    }
                    params.put(key, value);
                } catch (UnsupportedEncodingException e) {
                    e.printStackTrace();
                }
            }
        }
        return params;
    }

    private void serveStaticFile(String path, OutputStream out) throws IOException {
        if (path.equals("/"))
            path = "/index.html";
        String baseDir = WebFramework.getInstance().getStaticFilesLocation();
        // Intentar leer desde el classpath (target/classes)
        String resourcePath = baseDir + path;
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath)) {
            if (is != null) {
                byte[] content = is.readAllBytes();
                String contentType = getContentType(path);
                sendResponse(out, 200, contentType, content);
            } else {
                sendResponse(out, 404, "text/plain", "404 Not Found".getBytes());
            }
        }
    }

    private String getContentType(String path) {
        if (path.endsWith(".html"))
            return "text/html; charset=UTF-8";
        if (path.endsWith(".css"))
            return "text/css; charset=UTF-8";
        if (path.endsWith(".js"))
            return "application/javascript; charset=UTF-8";
        if (path.endsWith(".png"))
            return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg"))
            return "image/jpeg";
        return "text/plain; charset=UTF-8";
    }

    private void sendResponse(OutputStream out, int statusCode, String contentType, byte[] content) throws IOException {
        PrintWriter writer = new PrintWriter(out);
        writer.println("HTTP/1.1 " + statusCode + " OK");
        writer.println("Content-Type: " + contentType);
        writer.println("Content-Length: " + content.length);
        writer.println();
        writer.flush();
        out.write(content);
        out.flush();
    }
}
