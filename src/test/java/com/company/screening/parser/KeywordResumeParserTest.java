package com.company.screening.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.company.screening.exception.IncompleteResumeException;
import com.company.screening.model.EducationLevel;
import com.company.screening.model.ParsedResume;
import com.company.screening.model.ResumeFile;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class KeywordResumeParserTest {

    private final KeywordResumeParser parser = new KeywordResumeParser();

    private static ResumeFile file(String text) {
        return new ResumeFile("cv.txt", text);
    }

    @Test
    void parsesAllSections() throws Exception {
        ParsedResume p = parser.parse(file("Skills: Java, SQL ; Spring\nExperience: 7 years\nEducation: PhD"));
        assertEquals(Set.of("java", "sql", "spring"), p.skills());
        assertEquals(7, p.yearsExperience());
        assertEquals(EducationLevel.PHD, p.education());
    }

    @Test
    void educationIsOptional() throws Exception {
        ParsedResume p = parser.parse(file("Skills: java\nExperience: 2 years"));
        assertEquals(EducationLevel.NONE, p.education());
    }

    @Test
    void missingSkillsSectionIsIncomplete() {
        assertThrows(IncompleteResumeException.class, () -> parser.parse(file("Experience: 4 years")));
    }

    @Test
    void emptySkillsSectionIsIncomplete() {
        assertThrows(IncompleteResumeException.class,
                () -> parser.parse(file("Skills:  , ;\nExperience: 4 years")));
    }

    @ParameterizedTest
    @CsvSource({"Experience: lots", "Experience: -3", "Exp: 5 years", "no experience line at all"})
    void missingOrMalformedExperienceIsIncomplete(String line) {
        assertThrows(IncompleteResumeException.class, () -> parser.parse(file("Skills: java\n" + line)));
    }

    @ParameterizedTest
    @CsvSource({"Bachelors in Arts,BACHELORS", "Master of Science,MASTERS", "phd physics,PHD", "high school,NONE"})
    void educationLevelsAreRecognised(String text, EducationLevel expected) {
        assertEquals(expected, EducationLevel.fromText(text));
    }
}
