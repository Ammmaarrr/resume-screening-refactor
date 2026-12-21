package com.company.screening.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.company.screening.audit.AuditTrail;
import com.company.screening.audit.LoggingAuditTrail;
import com.company.screening.evaluation.AiEvaluator;
import com.company.screening.exception.EvaluationFailedException;
import com.company.screening.exception.IncompleteResumeException;
import com.company.screening.exception.InvalidCandidateException;
import com.company.screening.exception.UnsupportedFormatException;
import com.company.screening.model.Application;
import com.company.screening.model.Candidate;
import com.company.screening.model.Decision;
import com.company.screening.model.EducationLevel;
import com.company.screening.model.JobCriteria;
import com.company.screening.model.ParsedResume;
import com.company.screening.model.ResumeFile;
import com.company.screening.model.ScreeningResult;
import com.company.screening.parser.ResumeParser;
import com.company.screening.validation.CandidateValidator;
import com.company.screening.validation.ResumeValidator;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Test doubles used here:
 * MOCK  - parser and evaluator (behaviour is programmed, calls are verified);
 * STUB  - {@code when(...).thenReturn(...)} answers on those mocks, and the hand-written FixedParser below;
 * SPY   - a real LoggingAuditTrail wrapped with spy() so real logging still happens while calls are verified.
 */
@ExtendWith(MockitoExtension.class)
class ScreeningServiceTest {

    private static final Candidate SARA = new Candidate("Sara", "sara@mail.com");
    private static final ResumeFile CV = new ResumeFile("sara.pdf", "Skills: java\nExperience: 3 years");
    private static final JobCriteria JOB = new JobCriteria("Dev", Set.of("java"), 5);
    private static final ParsedResume PARSED = new ParsedResume(Set.of("java"), 3, EducationLevel.NONE);

    @Mock
    private ResumeParser parser;
    @Mock
    private AiEvaluator evaluator;
    private LoggingAuditTrail audit;
    private ScreeningService service;

    @BeforeEach
    void setUp() {
        audit = spy(new LoggingAuditTrail());
        service = new ScreeningService(new CandidateValidator(), new ResumeValidator(), parser, evaluator, audit);
    }

    /** Hand-written stub: always returns the same parsed resume. */
    private static final class FixedParser implements ResumeParser {
        @Override
        public ParsedResume parse(ResumeFile resume) {
            return PARSED;
        }
    }

    @ParameterizedTest(name = "score {0} -> {1}")
    @CsvSource({"100.0,SHORTLIST", "75.0,SHORTLIST", "74.99,REVIEW", "50.0,REVIEW", "49.99,REJECT", "0.0,REJECT"})
    void thresholdBoundariesMapToDecisions(double score, Decision expected) throws Exception {
        when(parser.parse(CV)).thenReturn(PARSED);
        when(evaluator.evaluate(PARSED, JOB)).thenReturn(score);

        ScreeningResult result = service.screen(SARA, CV, JOB);

        assertEquals(expected, result.decision());
        assertEquals(score, result.score(), 0.0001);
    }

    @Test
    void parserOutputIsPassedToEvaluator() throws Exception {
        when(parser.parse(CV)).thenReturn(PARSED);
        when(evaluator.evaluate(any(), any())).thenReturn(80.0);

        service.screen(SARA, CV, JOB);

        ArgumentCaptor<ParsedResume> captured = ArgumentCaptor.forClass(ParsedResume.class);
        verify(evaluator, times(1)).evaluate(captured.capture(), eq(JOB));
        assertEquals(PARSED, captured.getValue());
    }

    @Test
    void invalidCandidateFailsFastWithoutTouchingParserOrEvaluator() {
        Candidate bad = new Candidate("Sara", "nope");

        assertThrows(InvalidCandidateException.class, () -> service.screen(bad, CV, JOB));

        verifyNoInteractions(parser, evaluator);
    }

    @Test
    void unsupportedFormatFailsFastWithoutTouchingParserOrEvaluator() {
        ResumeFile exe = new ResumeFile("virus.exe", "Skills: java\nExperience: 3 years");

        assertThrows(UnsupportedFormatException.class, () -> service.screen(SARA, exe, JOB));

        verifyNoInteractions(parser, evaluator);
    }

    @Test
    void incompleteResumeFromParserPropagatesAndEvaluatorIsNeverCalled() throws Exception {
        when(parser.parse(CV)).thenThrow(new IncompleteResumeException("no skills"));

        assertThrows(IncompleteResumeException.class, () -> service.screen(SARA, CV, JOB));

        verify(evaluator, never()).evaluate(any(), any());
    }

    @Test
    void batchTurnsAiFailureIntoManualReviewAndKeepsGoing() throws Exception {
        Candidate omar = new Candidate("Omar", "omar@mail.com");
        when(parser.parse(any())).thenReturn(PARSED);
        when(evaluator.evaluate(any(), any()))
                .thenThrow(new EvaluationFailedException("model timeout", new RuntimeException("503")))
                .thenReturn(90.0);

        List<ScreeningResult> results = service.screenAll(
                List.of(new Application(SARA, CV), new Application(omar, CV)), JOB);

        assertEquals(Decision.REVIEW, results.get(0).decision());
        assertEquals(-1.0, results.get(0).score(), 0.0001);
        assertEquals(Decision.SHORTLIST, results.get(1).decision());
        verify(audit).record(eq("EVALUATION_FAILED"), eq("sara@mail.com"), anyString());
    }

    @Test
    void batchRejectsInvalidApplicationsWithReasonAndContinues() throws Exception {
        ScreeningService withStub = new ScreeningService(new CandidateValidator(), new ResumeValidator(),
                new FixedParser(), evaluator, audit);
        when(evaluator.evaluate(any(), any())).thenReturn(60.0);
        Application bad = new Application(new Candidate("", "x@y.com"), CV);
        Application good = new Application(SARA, CV);

        List<ScreeningResult> results = withStub.screenAll(List.of(bad, good), JOB);

        assertEquals(Decision.REJECT, results.get(0).decision());
        assertEquals("Candidate name is blank", results.get(0).reason());
        assertEquals(Decision.REVIEW, results.get(1).decision());
    }

    @Test
    void auditTrailRecordsReceivedAndDecidedInOrder() throws Exception {
        when(parser.parse(CV)).thenReturn(PARSED);
        when(evaluator.evaluate(PARSED, JOB)).thenReturn(55.0);

        service.screen(SARA, CV, JOB);

        org.mockito.InOrder order = org.mockito.Mockito.inOrder(audit);
        order.verify(audit).record(eq("RECEIVED"), eq("sara@mail.com"), anyString());
        order.verify(audit).record(eq("DECIDED"), eq("sara@mail.com"), anyString());
    }

    @Test
    void constructorRejectsNullCollaborators() {
        AuditTrail noAudit = mock(AuditTrail.class);
        assertThrows(NullPointerException.class,
                () -> new ScreeningService(null, new ResumeValidator(), parser, evaluator, noAudit));
    }
}
