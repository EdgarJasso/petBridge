package com.example.petstorebridge.exception;

public class PetstoreClientException extends RuntimeException {

    private final int statusCode;

    public PetstoreClientException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
