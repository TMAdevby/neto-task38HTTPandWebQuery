package org.example.Query;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Request {
    private final String method;
    private final String path;
    private final Map<String, String> headers;
    private final InputStream body;

    // Для query-параметров (уже есть)
    private final Map<String, List<String>> queryParams = new HashMap<>();

    // НОВОЕ: для form-параметров (x-www-form-urlencoded)
    private Map<String, List<String>> postParams = null; // lazy init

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

    // Парсинг query string (без изменений)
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

    // Методы для query (без изменений)
    public String getQueryParam(String name) {
        List<String> values = queryParams.get(name);
        return values == null || values.isEmpty() ? null : values.get(0);
    }

    public List<String> getQueryParams(String name) {
        return queryParams.getOrDefault(name, Collections.emptyList());
    }

    // НОВЫЕ МЕТОДЫ ДЛЯ FORM
    public String getPostParam(String name) {
        ensurePostParamsParsed();
        List<String> values = postParams.get(name);
        return (values == null || values.isEmpty()) ? null : values.get(0);
    }

    public List<String> getPostParams(String name) {
        ensurePostParamsParsed();
        return postParams.getOrDefault(name, Collections.emptyList());
    }

    // Ленивая инициализация form-параметров
    private void ensurePostParamsParsed() {
        if (postParams != null) return;

        postParams = new HashMap<>();
        String contentType = headers.get("Content-Type");

        // Проверяем, что тело — это x-www-form-urlencoded
        if (contentType != null && contentType.startsWith("application/x-www-form-urlencoded")) {
            try {
                byte[] bodyBytes = getBodyBytes();
                String bodyStr = new String(bodyBytes, StandardCharsets.UTF_8);
                if (!bodyStr.isEmpty()) {
                    parseFormParams(bodyStr, postParams);
                }
            } catch (IOException ignored) {
                // Игнорируем ошибки чтения тела
            }
        }
    }

    // Парсинг form-параметров (аналогичен query)
    private void parseFormParams(String body, Map<String, List<String>> params) {
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
            String value = keyValue.length == 2
                    ? URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8)
                    : "";
            params.computeIfAbsent(key, k -> new ArrayList<>()).add(value);
        }
    }

    // Геттеры (без изменений)
    public String getMethod() { return method; }
    public String getPath() { return path; }
    public Map<String, String> getHeaders() { return headers; }
    public InputStream getBody() { return body; }

    // Метод getBodyBytes() (без изменений)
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