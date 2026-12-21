package com.company.screening.exception;

/** Base type for every expected failure while screening an application. */
public class ScreeningException extends Exception {

    private static final long serialVersionUID = 1L;

    public ScreeningException(String message) {
        super(message);
    }

    public ScreeningException(String message, Throwable cause) {
        super(message, cause);
    }
}
