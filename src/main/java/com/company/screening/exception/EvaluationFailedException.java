package com.company.screening.exception;

/** The AI evaluation component failed (timeout, bad response, outage). */
public class EvaluationFailedException extends ScreeningException {

    private static final long serialVersionUID = 1L;

    public EvaluationFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
