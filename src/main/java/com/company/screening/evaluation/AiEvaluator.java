package com.company.screening.evaluation;

import com.company.screening.exception.EvaluationFailedException;
import com.company.screening.model.JobCriteria;
import com.company.screening.model.ParsedResume;

/** The AI scoring component. Returns a score from 0 to 100. */
public interface AiEvaluator {

    double evaluate(ParsedResume resume, JobCriteria job) throws EvaluationFailedException;
}
