import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

public class Main {
    static QuizOperations quiz;

    public static void main(String[] args) throws IOException {
        quiz = new QuizService();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        server.createContext("/", x -> {
            if (!x.getRequestURI().getPath().equals("/")) send(x, 404, "text/plain", "Not found");
            else send(x, 200, "text/html", Files.readString(Paths.get("web/index.html")));
        });
        server.createContext("/api/", Main::api);
        server.start();
        System.out.println("Quiz is running: open http://localhost:8080");
    }

    static void api(HttpExchange x) throws IOException {
        try {
            Map<String, String> in = new HashMap<>();
            String body = new String(x.getRequestBody().readNBytes(8192), StandardCharsets.UTF_8);
            for (String pair : body.split("&")) {
                String[] p = pair.split("=", 2);
                if (p.length == 2) in.put(p[0], URLDecoder.decode(p[1], StandardCharsets.UTF_8));
            }
            Object out;
            switch (x.getRequestURI().getPath()) {
                case "/api/subjects": out = quiz.subjects(); break;
                case "/api/start": out = quiz.start(in.get("name"), in.get("subject")); break;
                case "/api/submit": out = quiz.submit(in.get("session"), in); break;
                default: throw new IllegalArgumentException("Unknown action");
            }
            send(x, 200, "application/json", json(out));
        } catch (IllegalArgumentException e) {
            send(x, 400, "application/json", json(Map.of("error", e.getMessage())));
        } catch (RuntimeException e) {
            e.printStackTrace();
            send(x, 500, "application/json", json(Map.of("error", "Server error")));
        }
    }

    /** Converts Java collections to JSON. */
    static String json(Object o) {
        if (o instanceof Number || o instanceof Boolean) return o.toString();
        if (o instanceof Map) {
            StringJoiner j = new StringJoiner(",", "{", "}");
            ((Map<?, ?>) o).forEach((k, v) -> j.add(json(k) + ":" + json(v)));
            return j.toString();
        }
        if (o instanceof Collection) {
            StringJoiner j = new StringJoiner(",", "[", "]");
            for (Object v : (Collection<?>) o) j.add(json(v));
            return j.toString();
        }
        return "\"" + o.toString().replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    static void send(HttpExchange x, int code, String type, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        x.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        x.sendResponseHeaders(code, bytes.length);
        try (OutputStream out = x.getResponseBody()) { out.write(bytes); }
    }
}
