package com.company.screening.evaluation;

import com.company.screening.model.JobCriteria;
import com.company.screening.model.ParsedResume;
import java.util.Set;

/** Deterministic stand-in for the AI model: 60 points for skills, 30 for experience, 10 for education. */
public class WeightedScoreEvaluator implements AiEvaluator {

    static final double SKILL_WEIGHT = 60.0;
    static final double EXPERIENCE_WEIGHT = 30.0;

    @Override
    public double evaluate(ParsedResume resume, JobCriteria job) {
        double score = skillPoints(resume.skills(), job.requiredSkills())
                + experiencePoints(resume.yearsExperience(), job.targetYears())
                + resume.education().points();
        assert score >= 0 && score <= 100 : "score out of range: " + score;
        return score;
    }

    private static double skillPoints(Set<String> have, Set<String> required) {
        long matched = required.stream().filter(have::contains).count();
        return SKILL_WEIGHT * matched / required.size();
    }

    private static double experiencePoints(int years, int targetYears) {
        return EXPERIENCE_WEIGHT * Math.min(years, targetYears) / targetYears;
    }
}
