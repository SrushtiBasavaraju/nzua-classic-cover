package com.socotra.deployment.customer;

public class CustomExceptions {
    public static class RequestException extends Exception {
        public RequestException(String message) {
            super(message);
        }

        public RequestException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    public static class InvalidPremiumDetailException extends Exception {
        public InvalidPremiumDetailException(String message) {
            super(message);
        }

        public InvalidPremiumDetailException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
