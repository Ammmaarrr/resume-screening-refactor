package com.company.screening;

import com.company.screening.audit.LoggingAuditTrail;
import com.company.screening.evaluation.WeightedScoreEvaluator;
import com.company.screening.model.Application;
import com.company.screening.model.Candidate;
import com.company.screening.model.JobCriteria;
import com.company.screening.model.ResumeFile;
import com.company.screening.model.ScreeningResult;
import com.company.screening.parser.KeywordResumeParser;
import com.company.screening.service.ScreeningService;
import com.company.screening.validation.CandidateValidator;
import com.company.screening.validation.ResumeValidator;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Demo: screens a batch that includes good, weak, incomplete and invalid applications. */
@SuppressWarnings("PMD.SystemPrintln") // console demo
public final class ScreeningApp {

    private ScreeningApp() {
    }

    public static void main(String[] args) {
        Logger.getLogger("resume.audit").setLevel(Level.OFF); // audit lines are printed from the trail below
        LoggingAuditTrail audit = new LoggingAuditTrail();
        ScreeningService service = new ScreeningService(new CandidateValidator(), new ResumeValidator(),
                new KeywordResumeParser(), new WeightedScoreEvaluator(), audit);
        JobCriteria job = new JobCriteria("Java Developer", Set.of("java", "spring", "sql"), 5);

        List<Application> batch = List.of(
                app("Sara Khan", "sara@mail.com", "sara.pdf",
                        "Skills: Java, Spring, SQL\nExperience: 6 years\nEducation: Masters in CS"),
                app("Omar Ali", "omar@mail.com", "omar.docx",
                        "Skills: Java, SQL\nExperience: 3 years\nEducation: Bachelors"),
                app("Lena Fox", "lena@mail.com", "lena.txt",
                        "Skills: HTML, CSS\nExperience: 1 year\nEducation: none listed"),
                app("Zed Park", "zed@mail.com", "zed.exe", "Skills: Java\nExperience: 9 years\nEducation: PhD"),
                app("Ana Ruiz", "ana@mail.com", "ana.pdf", "I am a hard worker and love to learn new things."),
                app("Bad Email", "not-an-email", "bad.txt", "Skills: Java, Spring\nExperience: 5 years\nPhD"));

        System.out.println("=== Screening for: " + job.title() + " ===");
        for (ScreeningResult r : service.screenAll(batch, job)) {
            System.out.printf("%-10s %-9s score=%5.1f  %s%n", r.candidate().name(), r.decision(), r.score(), r.reason());
        }
        System.out.println();
        System.out.println("=== Audit trail ===");
        audit.entries().forEach(System.out::println);
    }

    private static Application app(String name, String email, String file, String content) {
        return new Application(new Candidate(name, email), new ResumeFile(file, content));
    }
}
