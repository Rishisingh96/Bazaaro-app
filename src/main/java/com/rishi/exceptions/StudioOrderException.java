package com.rishi.exceptions;

public class StudioOrderException extends Exception {
    public StudioOrderException(String message) {
        super(message);
    }

    public StudioOrderException(String message, Throwable cause) {
        super(message, cause);
    }
}