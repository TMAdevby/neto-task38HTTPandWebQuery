package org.example.Query;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        Server server = new Server();

        server.addHandler("GET", "/messages", (request, out) -> {
            String user = request.getQueryParam("user");    // из ?user=Max
            String limit = request.getQueryParam("limit");  // из ?limit=10

            String body = "User: " + (user != null ? user : "Guest") +
                    ", Limit: " + (limit != null ? limit : "default");

            String response = "HTTP/1.1 200 OK\r\nContent-Length: " + body.length() + "\r\n\r\n" + body;
            out.write(response.getBytes(StandardCharsets.UTF_8));
            out.flush();
        });

        // Обработчик для POST-запроса: отправка формы
        server.addHandler("POST", "/submit", (request, out) -> {
            // Получаем одно значение
            String title = request.getPostParam("title");

            // Получаем все значения (если поле повторяется)
            List<String> tags = request.getPostParams("tag");

            System.out.println("Title: " + title);
            System.out.println("Tags: " + tags);

            String response = "HTTP/1.1 200 OK\r\nContent-Length: 0\r\n\r\n";
            out.write(response.getBytes(StandardCharsets.UTF_8));
            out.flush();
        });

        // Запускаем сервер на порту 9999
        server.listen(9999);
    }
}
