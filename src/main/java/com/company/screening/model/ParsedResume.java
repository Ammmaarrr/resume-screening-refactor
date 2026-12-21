package com.company.screening.model;

import java.util.Set;

/** Structured data extracted from a resume. */
public record ParsedResume(Set<String> skills, int yearsExperience, EducationLevel education) {

    public ParsedResume {
        skills = Set.copyOf(skills);
        if (yearsExperience < 0) {
            throw new IllegalArgumentException("yearsExperience must not be negative");
        }
    }
}
