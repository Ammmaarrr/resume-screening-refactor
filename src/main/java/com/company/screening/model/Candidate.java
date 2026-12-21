package com.company.screening.model;

import java.util.Objects;

/** Who is applying. Immutable; business validation lives in CandidateValidator. */
public record Candidate(String name, String email) {

    public Candidate {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(email, "email");
    }
}
