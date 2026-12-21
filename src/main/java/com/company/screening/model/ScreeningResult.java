package com.company.screening.model;

/** Outcome for one application. {@code score} is 0 to 100, or -1 when no score could be computed. */
public record ScreeningResult(Candidate candidate, Decision decision, double score, String reason) {
}
