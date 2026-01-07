package org.example.Query;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Request {
    private final String method;
    private final String path; // ← теперь БЕЗ query string
    private final Map<String, String> headers;
    private final InputStream body;

    // НОВОЕ: хранилище для query-параметров
    private final Map<String, List<String>> queryParams = new HashMap<>();

    // ИЗМЕНЁННЫЙ конструктор: принимает fullPath (с ?...)
    public Request(String method, String fullPath, Map<String, String> headers, InputStream body) {
        this.method = method;
        this.headers = headers;
        this.body = body;

        // Парсим путь и query string
        if (fullPath == null || fullPath.isEmpty()) {
            this.path = "/";
        } else {
            String[] parts = fullPath.split("\\?", 2);
            this.path = parts[0].isEmpty() ? "/" : parts[0];
            if (parts.length == 2 && !parts[1].isEmpty()) {
                parseQueryParams(parts[1]);
            }
        }
    }

    // НОВЫЙ: парсинг query string
    private void parseQueryParams(String queryString) {
        String[] pairs = queryString.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
            String value = keyValue.length == 2
                    ? URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8)
                    : "";
            queryParams.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
        }
    }

    // НОВЫЕ методы для получения query-параметров
    public String getQueryParam(String name) {
        List<String> values = queryParams.get(name);
        return values == null || values.isEmpty() ? null : values.get(0);
    }

    public List<String> getQueryParams(String name) {
        return queryParams.getOrDefault(name, Collections.emptyList());
    }

    // Неизменные геттеры
    public String getMethod() { return method; }
    public String getPath() { return path; }
    public Map<String, String> getHeaders() { return headers; }
    public InputStream getBody() { return body; }

    // Ваш существующий метод (без изменений)
    public byte[] getBodyBytes() throws IOException {
        String lengthHeader = headers.get("Content-Length");
        if (lengthHeader == null) return new byte[0];
        try {
            int contentLength = Integer.parseInt(lengthHeader.trim());
            if (contentLength <= 0) return new byte[0];
            byte[] buffer = new byte[contentLength];
            int total = 0;
            while (total < contentLength) {
                int read = body.read(buffer, total, contentLength - total);
                if (read == -1) break;
                total += read;
            }
            return buffer;
        } catch (NumberFormatException e) {
            return new byte[0];
        }
    }
}