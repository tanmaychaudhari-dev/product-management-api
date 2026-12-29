package com.example.demo.exception;

public class ErrorResponse {

    private double status;
    private String message;

    public ErrorResponse (double status, String message) {
        this.status = status;
        this.message = message;
    }

    public double getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

}