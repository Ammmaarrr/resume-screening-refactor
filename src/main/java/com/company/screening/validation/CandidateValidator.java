package com.company.screening.validation;

import com.company.screening.exception.InvalidCandidateException;
import com.company.screening.model.Candidate;
import java.util.regex.Pattern;

/** Validates candidate details. One place for the rules the old code repeated in two methods. */
public class CandidateValidator {

    public static final int MAX_NAME_LENGTH = 50;
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public void validate(Candidate candidate) throws InvalidCandidateException {
        String name = candidate.name().trim();
        if (name.isEmpty()) {
            throw new InvalidCandidateException("Candidate name is blank");
        }
        if (name.length() > MAX_NAME_LENGTH) {
            throw new InvalidCandidateException("Candidate name is longer than " + MAX_NAME_LENGTH + " characters");
        }
        if (!EMAIL.matcher(candidate.email().trim()).matches()) {
            throw new InvalidCandidateException("Candidate email is not valid: " + candidate.email());
        }
    }
}
