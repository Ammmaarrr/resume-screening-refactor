package com.company.screening.exception;

/** Candidate name or email failed validation. */
public class InvalidCandidateException extends ScreeningException {

    private static final long serialVersionUID = 1L;

    public InvalidCandidateException(String message) {
        super(message);
    }
}
