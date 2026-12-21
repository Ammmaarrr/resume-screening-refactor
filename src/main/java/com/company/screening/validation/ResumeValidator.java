package com.company.screening.validation;

import com.company.screening.exception.IncompleteResumeException;
import com.company.screening.exception.UnsupportedFormatException;
import com.company.screening.model.ResumeFile;
import java.util.Locale;
import java.util.Set;

/** Checks an uploaded resume before any parsing happens (fail fast). */
public class ResumeValidator {

    public static final int MIN_CONTENT_LENGTH = 20;
    public static final int MAX_CONTENT_LENGTH = 1_000_000;
    private static final Set<String> SUPPORTED_EXTENSIONS = Set.of("pdf", "docx", "txt");

    public void validate(ResumeFile resume) throws UnsupportedFormatException, IncompleteResumeException {
        String extension = extensionOf(resume.fileName());
        if (!SUPPORTED_EXTENSIONS.contains(extension)) {
            throw new UnsupportedFormatException("Unsupported file format: ." + extension
                    + " (allowed: " + SUPPORTED_EXTENSIONS + ")");
        }
        int length = resume.content().trim().length();
        if (length < MIN_CONTENT_LENGTH) {
            throw new IncompleteResumeException("Resume is too short (" + length + " characters, minimum "
                    + MIN_CONTENT_LENGTH + ")");
        }
        if (length > MAX_CONTENT_LENGTH) {
            throw new IncompleteResumeException("Resume is too large (" + length + " characters)");
        }
    }

    private static String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
