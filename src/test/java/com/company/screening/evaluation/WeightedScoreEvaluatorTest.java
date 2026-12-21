package com.company.screening.evaluation;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.company.screening.model.EducationLevel;
import com.company.screening.model.JobCriteria;
import com.company.screening.model.ParsedResume;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Target experience is 5 years, so boundary values are 0, 4, 5, 6 and an extreme 40. */
class WeightedScoreEvaluatorTest {

    private final WeightedScoreEvaluator evaluator = new WeightedScoreEvaluator();
    private final JobCriteria job = new JobCriteria("Java Dev", Set.of("java", "spring", "sql"), 5);

    private double score(Set<String> skills, int years, EducationLevel edu) {
        return evaluator.evaluate(new ParsedResume(skills, years, edu), job);
    }

    @ParameterizedTest(name = "{0} years -> {1} experience points")
    @CsvSource({"0,0.0", "4,24.0", "5,30.0", "6,30.0", "40,30.0"})
    void experiencePointsAreCappedAtTarget(int years, double expectedPoints) {
        assertEquals(expectedPoints, score(Set.of("zzz"), years, EducationLevel.NONE), 0.0001);
    }

    @ParameterizedTest(name = "{0} matching skills -> {1}")
    @CsvSource({"0,0.0", "1,20.0", "2,40.0", "3,60.0"})
    void skillPointsGrowWithMatches(int matches, double expected) {
        Set<String> all = Set.of("java", "spring", "sql");
        Set<String> subset = all.stream().limit(matches).collect(java.util.stream.Collectors.toSet());
        assertEquals(expected, score(subset, 0, EducationLevel.NONE), 0.0001);
    }

    @Test
    void perfectCandidateScoresOneHundred() {
        assertEquals(100.0, score(Set.of("java", "spring", "sql"), 10, EducationLevel.PHD), 0.0001);
    }

    @Test
    void extraSkillsDoNotAddPoints() {
        assertEquals(60.0, score(Set.of("java", "spring", "sql", "go", "rust"), 0, EducationLevel.NONE), 0.0001);
    }

    @Test
    void unrelatedSkillsScoreZero() {
        assertEquals(0.0, score(Set.of("cobol"), 0, EducationLevel.NONE), 0.0001);
    }
}
