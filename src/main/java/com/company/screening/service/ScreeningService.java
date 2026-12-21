package com.company.screening.service;

import com.company.screening.audit.AuditTrail;
import com.company.screening.evaluation.AiEvaluator;
import com.company.screening.exception.EvaluationFailedException;
import com.company.screening.exception.ScreeningException;
import com.company.screening.model.Application;
import com.company.screening.model.Candidate;
import com.company.screening.model.Decision;
import com.company.screening.model.JobCriteria;
import com.company.screening.model.ParsedResume;
import com.company.screening.model.ResumeFile;
import com.company.screening.model.ScreeningResult;
import com.company.screening.parser.ResumeParser;
import com.company.screening.validation.CandidateValidator;
import com.company.screening.validation.ResumeValidator;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Orchestrates screening. Failure policy:
 * <ul>
 *   <li>Invalid candidate or resume: fail fast. {@link #screen} throws before any AI work is done.</li>
 *   <li>{@link #screenAll}: fail safe. One bad application never stops the batch. Invalid ones become
 *       REJECT with a reason, and an AI failure becomes REVIEW so a person decides instead of the
 *       candidate being rejected by an outage.</li>
 * </ul>
 */
public class ScreeningService {

    public static final double SHORTLIST_THRESHOLD = 75.0;
    public static final double REVIEW_THRESHOLD = 50.0;
    private static final double NO_SCORE = -1.0;

    private final CandidateValidator candidateValidator;
    private final ResumeValidator resumeValidator;
    private final ResumeParser parser;
    private final AiEvaluator evaluator;
    private final AuditTrail audit;

    public ScreeningService(CandidateValidator candidateValidator, ResumeValidator resumeValidator,
                            ResumeParser parser, AiEvaluator evaluator, AuditTrail audit) {
        this.candidateValidator = Objects.requireNonNull(candidateValidator);
        this.resumeValidator = Objects.requireNonNull(resumeValidator);
        this.parser = Objects.requireNonNull(parser);
        this.evaluator = Objects.requireNonNull(evaluator);
        this.audit = Objects.requireNonNull(audit);
    }

    /** Fail-fast path for a single application. */
    public ScreeningResult screen(Candidate candidate, ResumeFile resume, JobCriteria job) throws ScreeningException {
        audit.record("RECEIVED", candidate.email(), "file=" + resume.fileName());
        candidateValidator.validate(candidate);
        resumeValidator.validate(resume);
        ParsedResume parsed = parser.parse(resume);
        double score = evaluator.evaluate(parsed, job);
        ScreeningResult result = new ScreeningResult(candidate, decide(score), score, "score " + score);
        assert result.decision() != null;
        audit.record("DECIDED", candidate.email(), result.decision() + " score=" + score);
        return result;
    }

    /** Fail-safe path: always returns one result per application, in order. */
    public List<ScreeningResult> screenAll(List<Application> applications, JobCriteria job) {
        List<ScreeningResult> results = new ArrayList<>();
        for (Application application : applications) {
            results.add(screenSafely(application, job));
        }
        return results;
    }

    static Decision decide(double score) {
        if (score >= SHORTLIST_THRESHOLD) {
            return Decision.SHORTLIST;
        }
        if (score >= REVIEW_THRESHOLD) {
            return Decision.REVIEW;
        }
        return Decision.REJECT;
    }

    private ScreeningResult screenSafely(Application application, JobCriteria job) {
        Candidate candidate = application.candidate();
        try {
            return screen(candidate, application.resume(), job);
        } catch (EvaluationFailedException e) {
            audit.record("EVALUATION_FAILED", candidate.email(), e.getMessage());
            return new ScreeningResult(candidate, Decision.REVIEW, NO_SCORE,
                    "AI evaluation failed, sent to manual review");
        } catch (ScreeningException e) {
            audit.record("REJECTED_INVALID", candidate.email(), e.getMessage());
            return new ScreeningResult(candidate, Decision.REJECT, NO_SCORE, e.getMessage());
        }
    }
}
