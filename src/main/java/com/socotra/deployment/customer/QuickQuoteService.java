package com.socotra.deployment.customer;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.http.HttpRequest;
import java.util.List;
import java.util.Map;

public class QuickQuoteService {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger logger = LoggerFactory.getLogger(QuickQuoteService.class);


    public static List<QuickQuoteResult> getQuickQuote(String url, List<QuickQuoteParams> params, String channelId, String appId, String clientId, String clientSecret) throws Exception {
        String jsonBody = objectMapper.writeValueAsString(params);
        HttpRequest.BodyPublisher body = HttpRequest.BodyPublishers.ofString(jsonBody);
        String endpoint = "/api/quotes/estimates";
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
        TypeReference<List<QuickQuoteResult>> typeReference = new TypeReference<List<QuickQuoteResult>>() {};

        return objectMapper.readValue(response, typeReference);
    }
}
