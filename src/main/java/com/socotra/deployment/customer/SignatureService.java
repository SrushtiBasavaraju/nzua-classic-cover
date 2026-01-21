package com.socotra.deployment.customer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.http.HttpRequest;
import java.util.List;
import java.util.Map;

public class SignatureService {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    private static final Logger logger = LoggerFactory.getLogger(SignatureService.class);

    public static SignatureResult getSignature(String url, String apiKey, List<String> publicIds) throws Exception {
        logger.info("Signature Service - " + publicIds);
        HttpRequest.BodyPublisher body = HttpHelper.mapToJsonBody(Map.of("publicIds", publicIds));
        String endpoint = "/file/url/batch";
        Map<String, String> headers = Map.of(
                "Content-Type", "application/json",
                "Authorization", apiKey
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
            //prevent throwing to go through document generation even if signature is not available
            logger.error("Failed to fetch signature for publicId=" + body, e);
            return null;
        }
        objectMapper.registerModule(new JavaTimeModule());

        return objectMapper.readValue(response, SignatureResult.class);
    }
}
