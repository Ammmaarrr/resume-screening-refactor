package com.company.screening.exception;

/** The resume is empty, too short, or is missing a required section. */
public class IncompleteResumeException extends ScreeningException {

    private static final long serialVersionUID = 1L;

    public IncompleteResumeException(String message) {
        super(message);
    }
}
