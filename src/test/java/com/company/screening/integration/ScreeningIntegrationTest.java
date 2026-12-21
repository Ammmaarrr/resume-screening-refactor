package com.company.screening.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.company.screening.audit.LoggingAuditTrail;
import com.company.screening.evaluation.AiEvaluator;
import com.company.screening.evaluation.WeightedScoreEvaluator;
import com.company.screening.exception.EvaluationFailedException;
import com.company.screening.exception.UnsupportedFormatException;
import com.company.screening.model.Application;
import com.company.screening.model.Candidate;
import com.company.screening.model.Decision;
import com.company.screening.model.JobCriteria;
import com.company.screening.model.ResumeFile;
import com.company.screening.model.ScreeningResult;
import com.company.screening.parser.KeywordResumeParser;
import com.company.screening.service.ScreeningService;
import com.company.screening.validation.CandidateValidator;
import com.company.screening.validation.ResumeValidator;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Real validators, real parser, real evaluator and real audit trail wired together. No mocks. */
class ScreeningIntegrationTest {

    private static final JobCriteria JOB = new JobCriteria("Java Developer", Set.of("java", "spring", "sql"), 5);
    private LoggingAuditTrail audit;
    private ScreeningService service;

    @BeforeEach
    void setUp() {
        audit = new LoggingAuditTrail();
        service = new ScreeningService(new CandidateValidator(), new ResumeValidator(),
                new KeywordResumeParser(), new WeightedScoreEvaluator(), audit);
    }

    private static Application app(String name, String email, String file, String content) {
        return new Application(new Candidate(name, email), new ResumeFile(file, content));
    }

    @Test
    void strongCandidateIsShortlisted() throws Exception {
        ScreeningResult r = service.screen(new Candidate("Sara", "sara@mail.com"),
                new ResumeFile("sara.pdf", "Skills: Java, Spring, SQL\nExperience: 6 years\nEducation: Masters"), JOB);
        assertEquals(Decision.SHORTLIST, r.decision());
        assertEquals(98.0, r.score(), 0.0001);
    }

    @Test
    void middleCandidateGoesToReview() throws Exception {
        ScreeningResult r = service.screen(new Candidate("Omar", "omar@mail.com"),
                new ResumeFile("omar.docx", "Skills: Java, SQL\nExperience: 3 years\nEducation: Bachelors"), JOB);
        assertEquals(Decision.REVIEW, r.decision());
        assertEquals(63.0, r.score(), 0.0001);
    }

    @Test
    void weakCandidateIsRejected() throws Exception {
        ScreeningResult r = service.screen(new Candidate("Lena", "lena@mail.com"),
                new ResumeFile("lena.txt", "Skills: HTML, CSS\nExperience: 1 year"), JOB);
        assertEquals(Decision.REJECT, r.decision());
    }

    @Test
    void unsupportedFormatThrowsFromRealValidator() {
        assertThrows(UnsupportedFormatException.class, () -> service.screen(new Candidate("Zed", "zed@mail.com"),
                new ResumeFile("zed.exe", "Skills: Java\nExperience: 9 years"), JOB));
    }

    @Test
    void mixedBatchProducesOneResultPerApplicationInOrder() {
        List<Application> batch = List.of(
                app("Sara", "sara@mail.com", "sara.pdf", "Skills: Java, Spring, SQL\nExperience: 6 years\nEducation: Masters"),
                app("Zed", "zed@mail.com", "zed.exe", "Skills: Java\nExperience: 9 years"),
                app("Ana", "ana@mail.com", "ana.pdf", "I am a hard worker and love to learn new things."),
                app("Bob", "bad-email", "bob.txt", "Skills: Java\nExperience: 2 years"),
                app("Omar", "omar@mail.com", "omar.docx", "Skills: Java, SQL\nExperience: 3 years\nEducation: Bachelors"));

        List<ScreeningResult> results = service.screenAll(batch, JOB);

        assertEquals(List.of(Decision.SHORTLIST, Decision.REJECT, Decision.REJECT, Decision.REJECT, Decision.REVIEW),
                results.stream().map(ScreeningResult::decision).toList());
        assertTrue(results.get(1).reason().contains("Unsupported file format"));
        assertTrue(results.get(2).reason().contains("Skills"));
        assertTrue(results.get(3).reason().contains("email"));
    }

    @Test
    void auditTrailCapturesEveryApplicationInTheBatch() {
        service.screenAll(List.of(
                app("Sara", "sara@mail.com", "sara.pdf", "Skills: Java, Spring, SQL\nExperience: 6 years"),
                app("Zed", "zed@mail.com", "zed.exe", "Skills: Java\nExperience: 9 years")), JOB);

        List<String> entries = audit.entries();
        assertEquals(1, entries.stream().filter(e -> e.startsWith("DECIDED | sara@mail.com")).count());
        assertEquals(1, entries.stream().filter(e -> e.startsWith("REJECTED_INVALID | zed@mail.com")).count());
        assertEquals(2, entries.stream().filter(e -> e.startsWith("RECEIVED")).count());
    }

    @Test
    void realServiceRoutesEvaluatorOutageToManualReview() {
        AiEvaluator outage = (resume, job) -> {
            throw new EvaluationFailedException("model down", new IllegalStateException("503"));
        };
        ScreeningService failing = new ScreeningService(new CandidateValidator(), new ResumeValidator(),
                new KeywordResumeParser(), outage, audit);

        List<ScreeningResult> results = failing.screenAll(List.of(
                app("Sara", "sara@mail.com", "sara.pdf", "Skills: Java, Spring, SQL\nExperience: 6 years")), JOB);

        assertEquals(Decision.REVIEW, results.get(0).decision());
        assertTrue(audit.entries().stream().anyMatch(e -> e.startsWith("EVALUATION_FAILED")));
    }
}
