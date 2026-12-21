package com.company.screening.exception;

/** The uploaded file type is not one we can read. */
public class UnsupportedFormatException extends ScreeningException {

    private static final long serialVersionUID = 1L;

    public UnsupportedFormatException(String message) {
        super(message);
    }
}
