package org.example.Query;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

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
        server.addHandler("POST", "/messages", (request, responseStream) -> {
            // Читаем тело запроса (в формате: text=Значение)
            byte[] bodyBytes = request.getBodyBytes();
            String rawBody = new String(bodyBytes, StandardCharsets.UTF_8);

            // Декодируем URL-кодировку (например, %D0%9F → П)
            String decodedBody = URLDecoder.decode(rawBody, StandardCharsets.UTF_8);
            System.out.println("Received (decoded): " + decodedBody);

            // Отправляем ответ
            String response = "HTTP/1.1 201 Created\r\nContent-Length: 0\r\n\r\n";
            responseStream.write(response.getBytes(StandardCharsets.UTF_8));
            responseStream.flush();
        });

        // Запускаем сервер на порту 9999
        server.listen(9999);
    }
}
