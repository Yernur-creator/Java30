import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.awt.Desktop;
import java.io.IOException;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Браузерден келетін сұранысты қолданыстағы Java есептеріне бағыттайды. */
public class WebServer {
    private static final int MAX_BODY = 262144;
    private static final java.nio.charset.Charset UTF8 = StandardCharsets.UTF_8;

    public static void main(String[] args) throws Exception {
        int port = 8765;
        boolean openBrowser = true;
        boolean fixedPort = false;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--no-browser")) openBrowser = false;
            else if (args[i].equals("--port") && i + 1 < args.length) {
                port = Integer.parseInt(args[++i]); fixedPort = true;
            }
            else if (args[i].equals("--strictPort")) { /* Preview runner flag. */ }
            else if (args[i].equals("--host") && i + 1 < args.length) {
                if (!args[++i].equals("127.0.0.1")) throw new IllegalArgumentException("Тек жергілікті интерфейс қолданылады");
            }
            else throw new IllegalArgumentException("Белгісіз параметр: " + args[i]);
        }
        Input.require(port >= 1 && port <= 65535, "Порт 1–65535 болуы керек");
        Path home = findHome();
        String taskJson = Files.readString(home.resolve("docs/student_tasks.json"), UTF8);
        HttpServer server = bind(port, fixedPort);
        port = server.getAddress().getPort();
        String origin = "http://127.0.0.1:" + port;
        server.createContext("/", exchange -> {
            try {
                String requestPath = exchange.getRequestURI().getPath();
                if ((requestPath.equals("/api/run") || requestPath.equals("/api/check"))) {
                    solve(exchange, origin);
                } else if (!exchange.getRequestMethod().equals("GET")) {
                    send(exchange, 405, "application/json", "{\"error\":\"GET немесе POST әдісін қолданыңыз\"}");
                } else if (requestPath.equals("/api/tasks")) {
                    send(exchange, 200, "application/json", taskJson);
                } else if (requestPath.equals("/api/health")) {
                    send(exchange, 200, "application/json", "{\"application\":\"Java30\",\"tasks\":30,\"mode\":\"code-editor\"}");
                } else if (requestPath.equals("/") || requestPath.equals("/index.html")) {
                    file(exchange, home.resolve("web/index.html"), "text/html");
                } else if (requestPath.equals("/style.css")) {
                    file(exchange, home.resolve("web/style.css"), "text/css");
                } else if (requestPath.equals("/app.js")) {
                    file(exchange, home.resolve("web/app.js"), "text/javascript");
                } else if (requestPath.matches("/flowcharts/task_(0[1-9]|[12][0-9]|30)\\.png")) {
                    file(exchange, home.resolve("docs" + requestPath), "image/png");
                } else {
                    send(exchange, 404, "application/json", "{\"error\":\"Бет табылмады\"}");
                }
            } catch (Exception e) {
                send(exchange, 500, "application/json", "{\"error\":\"Сұранысты өңдеу кезінде қате шықты\"}");
            } finally { exchange.close(); }
        });
        Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(0)));
        server.start();
        System.out.println("Java30 веб-платформасы іске қосылды: " + origin);
        System.out.println("Есептерді браузерде орындаңыз. Серверді тоқтату: Ctrl+C.");
        if (openBrowser && Desktop.isDesktopSupported()) {
            try { Desktop.getDesktop().browse(URI.create(origin)); }
            catch (Exception e) { System.out.println("Браузерде осы сілтемені ашыңыз: " + origin); }
        }
    }

    private static HttpServer bind(int preferred, boolean fixed) throws IOException {
        for (int offset = 0; offset < (fixed ? 1 : 20); offset++) {
            try { return HttpServer.create(new InetSocketAddress("127.0.0.1", preferred + offset), 0); }
            catch (BindException ex) { if (fixed || offset == 19) throw ex; }
        }
        throw new IOException("Бос порт табылмады");
    }

    private static Path findHome() throws Exception {
        Path from = Paths.get(System.getProperty("java30.home", ".")).toAbsolutePath().normalize();
        if (Files.isRegularFile(from.resolve("web/index.html"))) return from;
        from = Paths.get(WebServer.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        for (Path p = from; p != null; p = p.getParent())
            if (Files.isRegularFile(p.resolve("web/index.html"))) return p;
        throw new IOException("web бумасы табылмады. Java30 бумасынан іске қосыңыз.");
    }

    private static void solve(HttpExchange exchange, String origin) throws IOException {
        if (!exchange.getRequestMethod().equals("POST")) {
            send(exchange, 405, "application/json", "{\"error\":\"POST әдісі қажет\"}"); return;
        }
        String source = exchange.getRequestHeaders().getFirst("Origin");
        if (source != null && !source.equals(origin) &&
                !source.equals(origin.replace("127.0.0.1", "localhost")) &&
                !"same-origin".equals(exchange.getRequestHeaders().getFirst("Sec-Fetch-Site"))) {
            send(exchange, 403, "application/json", "{\"error\":\"Басқа сайттан сұраныс қабылданбайды\"}"); return;
        }
        byte[] bytes = exchange.getRequestBody().readNBytes(MAX_BODY + 1);
        if (bytes.length > MAX_BODY) {
            send(exchange, 413, "application/json", "{\"error\":\"Деректер тым ұзын\"}"); return;
        }
        try {
            Map<String,String> fields = new HashMap<>();
            for (String pair : new String(bytes, UTF8).split("&")) {
                String[] parts = pair.split("=", 2);
                fields.put(URLDecoder.decode(parts[0], UTF8),
                    parts.length == 2 ? URLDecoder.decode(parts[1], UTF8) : "");
            }
            int id = Integer.parseInt(fields.getOrDefault("task", ""));
            Input.require(id >= 1 && id <= 30, "Есеп нөмірі 1–30 болуы керек");
            String data = fields.getOrDefault("data", "");
            String code = fields.getOrDefault("source", "");
            send(exchange, 200, "application/json", CodeRunner.execute(code, data, id,
                exchange.getRequestURI().getPath().equals("/api/check")));
        } catch (IllegalArgumentException | NoSuchElementException e) {
            String message = e.getMessage();
            if (message == null || message.startsWith("For input string")) message = "Есеп нөмірін дұрыс таңдаңыз";
            send(exchange, 400, "application/json", "{\"error\":" + quote(message) + "}");
        }
    }

    private static String quote(String text) {
        StringBuilder b = new StringBuilder("\"");
        for (char ch : text.toCharArray()) {
            switch (ch) {
                case '"': b.append("\\\""); break;
                case '\\': b.append("\\\\"); break;
                case '\n': b.append("\\n"); break;
                case '\r': b.append("\\r"); break;
                case '\t': b.append("\\t"); break;
                default:
                    if (ch < 32) b.append(String.format("\\u%04x", (int)ch));
                    else b.append(ch);
            }
        }
        return b.append('"').toString();
    }
    private static void file(HttpExchange exchange, Path path, String type) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        headers(exchange, type);
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
    private static void send(HttpExchange exchange, int status, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(UTF8);
        headers(exchange, type);
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
    private static void headers(HttpExchange exchange, String type) {
        exchange.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("Content-Security-Policy",
            "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self'; object-src 'none'; frame-ancestors 'none'");
    }
}
