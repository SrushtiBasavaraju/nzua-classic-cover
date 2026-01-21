package com.socotra.deployment.customer;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.StringJoiner;

public class HttpHelper {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final HttpClient client = HttpClient.newHttpClient();

    // Define default headers
    private static final Map<String, String> defaultHeaders = Map.of(
            "Content-Type", "application/json",
            "Accept", "application/json"
    );

    public static HttpRequest.BodyPublisher mapToJsonBody(Map<String, Object> bodyMap) throws Exception {
        String json = objectMapper.writeValueAsString(bodyMap);
        return HttpRequest.BodyPublishers.ofString(json);
    }

    public static String sendHttpRequest(
            String baseUrl,
            String method,
            HttpRequest.BodyPublisher bodyPublisher,
            Map<String, String> headers,
            Map<String, String> pathParams,
            Map<String, String> queryParams
    ) throws CustomExceptions.RequestException {
        try {
            String resolvedUrl = resolvePathParams(baseUrl, pathParams);
            if (queryParams != null && !queryParams.isEmpty()) {
                resolvedUrl += "?" + buildQueryString(queryParams);
            }

            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(resolvedUrl));

            Map<String, String> allHeaders = new HashMap<>(defaultHeaders);
            if (headers != null) {
                allHeaders.putAll(headers);
            }
            allHeaders.forEach(requestBuilder::header);

            switch (method.toUpperCase()) {
                case "GET" -> requestBuilder.GET();
                case "POST" -> requestBuilder.POST(bodyPublisher != null ? bodyPublisher : HttpRequest.BodyPublishers.noBody());
                case "PUT" -> requestBuilder.PUT(bodyPublisher != null ? bodyPublisher : HttpRequest.BodyPublishers.noBody());
                case "DELETE" -> {
                    if (bodyPublisher != null) {
                        requestBuilder.method("DELETE", bodyPublisher);
                    } else {
                        requestBuilder.DELETE();
                    }
                }
                default -> throw new IllegalArgumentException("Unsupported HTTP method: " + method);
            }

            HttpResponse<String> response = client.send(requestBuilder.build(), HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 400) {
                throw new CustomExceptions.RequestException("HTTP request failed with status: " + response.statusCode() + ", body: " + response.body());
            }

            return response.body();

        } catch (IOException e) {
            throw new CustomExceptions.RequestException("Failed to send HTTP request", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CustomExceptions.RequestException("HTTP request was interrupted", e);
        }
    }

    private static String resolvePathParams(String url, Map<String, String> pathParams) {
        if (pathParams == null || pathParams.isEmpty()) return url;
        for (Map.Entry<String, String> entry : pathParams.entrySet()) {
            url = url.replace("{" + entry.getKey() + "}", encode(entry.getValue()));
        }
        return url;
    }

    private static String buildQueryString(Map<String, String> queryParams) {
        StringJoiner joiner = new StringJoiner("&");
        for (Map.Entry<String, String> entry : queryParams.entrySet()) {
            joiner.add(encode(entry.getKey()) + "=" + encode(entry.getValue()));
        }
        return joiner.toString();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
