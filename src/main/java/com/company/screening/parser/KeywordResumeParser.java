package com.company.screening.parser;

import com.company.screening.exception.IncompleteResumeException;
import com.company.screening.model.EducationLevel;
import com.company.screening.model.ParsedResume;
import com.company.screening.model.ResumeFile;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Reads resumes written with simple "Skills:", "Experience:" and "Education:" lines.
 * Skills and experience are mandatory; education is optional.
 */
public class KeywordResumeParser implements ResumeParser {

    private static final Pattern SKILLS = Pattern.compile("(?im)^skills:\\s*(.+)$");
    private static final Pattern EXPERIENCE = Pattern.compile("(?im)^experience:\\s*(\\d{1,2})\\b");
    private static final Pattern EDUCATION = Pattern.compile("(?im)^education:\\s*(.+)$");

    @Override
    public ParsedResume parse(ResumeFile resume) throws IncompleteResumeException {
        String text = resume.content();
        Set<String> skills = parseSkills(text);
        int years = parseYears(text);
        EducationLevel education = parseEducation(text);
        return new ParsedResume(skills, years, education);
    }

    private static Set<String> parseSkills(String text) throws IncompleteResumeException {
        Matcher m = SKILLS.matcher(text);
        if (!m.find()) {
            throw new IncompleteResumeException("Resume has no 'Skills:' section");
        }
        Set<String> skills = Arrays.stream(m.group(1).split("[,;]"))
                .map(s -> s.trim().toLowerCase(Locale.ROOT))
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
        if (skills.isEmpty()) {
            throw new IncompleteResumeException("'Skills:' section is empty");
        }
        return skills;
    }

    private static int parseYears(String text) throws IncompleteResumeException {
        Matcher m = EXPERIENCE.matcher(text);
        if (!m.find()) {
            throw new IncompleteResumeException("Resume has no valid 'Experience: <years>' line");
        }
        return Integer.parseInt(m.group(1));
    }

    private static EducationLevel parseEducation(String text) {
        Matcher m = EDUCATION.matcher(text);
        return m.find() ? EducationLevel.fromText(m.group(1)) : EducationLevel.NONE;
    }
}
