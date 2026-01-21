package com.socotra.deployment.customer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.http.HttpRequest;
import java.util.Map;

public class RatingService {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger logger = LoggerFactory.getLogger(RatingService.class);

    public static String callHealthCheck(String url, String clientId, String clientSecret) throws Exception {
        HttpRequest.BodyPublisher body = HttpHelper.mapToJsonBody(Map.of());

        String endpoint = "/api/healthCheck";
        Map<String, String> headers = Map.of(
                "x-client-id", clientId,
                "x-client-secret", clientSecret
        );

        String response = null;
        try {
            response = HttpHelper.sendHttpRequest(
                    url + endpoint,
                    "GET",
                    body,
                    null,
                    null,
                    null
            );
        } catch (CustomExceptions.RequestException e) {
            logger.error("HTTP request failed: " + e.getMessage(), e);
            throw e;
        }

        return response;
    }

    public static RatingResult getRating(String url, RatingDTO dto, String channelId, String appId, String clientId, String clientSecret) throws Exception {
        HttpRequest.BodyPublisher body = HttpHelper.mapToJsonBody(dto.toMap());
        String endpoint = "/api/rates";
        Map<String, String> headers = Map.of(
                "x-channel-id", channelId,
                "x-application-id", appId,
                "x-client-id", clientId,
                "x-client-secret", clientSecret
        );

        String response = null;
        try {
            response = HttpHelper.sendHttpRequest(
                    url + endpoint,
                    "POST",
                    body,
                    headers,
                    null,
                    null
            );
        } catch (CustomExceptions.RequestException e) {
            logger.error("HTTP request failed: " + e.getMessage(), e);
            throw e;
        }
        objectMapper.registerModule(new JavaTimeModule());

        return objectMapper.readValue(response, RatingResult.class);
    }
}
