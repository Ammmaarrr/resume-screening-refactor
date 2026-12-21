package com.company.screening.model;

import java.util.Set;

/** What the job asks for. Replaces the if/else chain on job-title strings in the old code. */
public record JobCriteria(String title, Set<String> requiredSkills, int targetYears) {

    public JobCriteria {
        requiredSkills = Set.copyOf(requiredSkills);
        if (requiredSkills.isEmpty()) {
            throw new IllegalArgumentException("A job needs at least one required skill");
        }
        if (targetYears <= 0) {
            throw new IllegalArgumentException("targetYears must be positive");
        }
    }
}
