package com.company.screening.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.company.screening.exception.InvalidCandidateException;
import com.company.screening.model.Candidate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Equivalence partitions for name: blank (invalid) | 1..50 chars (valid) | over 50 (invalid).
 * Boundary values: 0, 1, 50, 51 characters. Email partitions: well-formed | no @ | no domain dot | spaces.
 */
class CandidateValidatorTest {

    private final CandidateValidator validator = new CandidateValidator();

    @ParameterizedTest(name = "name length {0} is valid")
    @ValueSource(ints = {1, 2, 49, 50})
    @DisplayName("BVA: valid name lengths at and inside the boundary")
    void acceptsValidNameLengths(int length) {
        assertDoesNotThrow(() -> validator.validate(new Candidate("a".repeat(length), "a@b.com")));
    }

    @ParameterizedTest(name = "name length {0} is invalid")
    @ValueSource(ints = {0, 51, 200})
    @DisplayName("BVA: invalid name lengths just outside the boundary")
    void rejectsInvalidNameLengths(int length) {
        assertThrows(InvalidCandidateException.class,
                () -> validator.validate(new Candidate("a".repeat(length), "a@b.com")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"   ", "\t"})
    @DisplayName("EP: whitespace-only name is blank")
    void rejectsWhitespaceName(String name) {
        assertThrows(InvalidCandidateException.class, () -> validator.validate(new Candidate(name, "a@b.com")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"a@b.com", "first.last@uni.edu.pk", "x+tag@mail.org"})
    @DisplayName("EP: well-formed emails")
    void acceptsValidEmails(String email) {
        assertDoesNotThrow(() -> validator.validate(new Candidate("Sara", email)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "plainaddress", "@no-user.com", "user@nodot", "us er@mail.com", "a@@b.com"})
    @DisplayName("EP: malformed emails")
    void rejectsInvalidEmails(String email) {
        assertThrows(InvalidCandidateException.class, () -> validator.validate(new Candidate("Sara", email)));
    }
}
