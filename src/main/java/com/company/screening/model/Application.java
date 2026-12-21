package com.company.screening.model;

/** One job application: a candidate and the resume they uploaded. */
public record Application(Candidate candidate, ResumeFile resume) {
}
