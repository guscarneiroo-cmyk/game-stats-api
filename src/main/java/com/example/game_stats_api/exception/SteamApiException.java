package com.example.game_stats_api.exception;

import org.springframework.http.HttpStatus;

public class SteamApiException extends RuntimeException {

    private final HttpStatus status;

    public SteamApiException(String message) {
        super(message);
        this.status = HttpStatus.BAD_GATEWAY;
    }

    public SteamApiException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public SteamApiException(String message, Throwable cause) {
        super(message, cause);
        this.status = HttpStatus.BAD_GATEWAY;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
