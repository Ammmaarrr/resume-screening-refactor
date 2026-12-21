package com.company.screening.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.company.screening.exception.IncompleteResumeException;
import com.company.screening.exception.UnsupportedFormatException;
import com.company.screening.model.ResumeFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Partitions: supported extension | unsupported | none. Length boundaries: 19/20 and 1,000,000/1,000,001. */
class ResumeValidatorTest {

    private static final String BODY = "x".repeat(ResumeValidator.MIN_CONTENT_LENGTH);
    private final ResumeValidator validator = new ResumeValidator();

    @ParameterizedTest
    @ValueSource(strings = {"cv.pdf", "cv.docx", "cv.txt", "CV.PDF", "my.cv.final.Docx"})
    void acceptsSupportedFormatsCaseInsensitively(String fileName) {
        assertDoesNotThrow(() -> validator.validate(new ResumeFile(fileName, BODY)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"cv.exe", "cv.png", "cv.doc", "cv", "cv.", ".hidden"})
    void rejectsUnsupportedFormats(String fileName) {
        assertThrows(UnsupportedFormatException.class, () -> validator.validate(new ResumeFile(fileName, BODY)));
    }

    @Test
    void acceptsContentExactlyAtMinimumLength() {
        assertDoesNotThrow(() -> validator.validate(new ResumeFile("a.txt", "x".repeat(20))));
    }

    @Test
    void rejectsContentOneBelowMinimumLength() {
        assertThrows(IncompleteResumeException.class,
                () -> validator.validate(new ResumeFile("a.txt", "x".repeat(19))));
    }

    @Test
    void rejectsEmptyAndBlankContent() {
        assertThrows(IncompleteResumeException.class, () -> validator.validate(new ResumeFile("a.txt", "")));
        assertThrows(IncompleteResumeException.class,
                () -> validator.validate(new ResumeFile("a.txt", " ".repeat(500))));
    }

    @Test
    void acceptsContentExactlyAtMaximumLength() {
        assertDoesNotThrow(() -> validator.validate(
                new ResumeFile("a.txt", "x".repeat(ResumeValidator.MAX_CONTENT_LENGTH))));
    }

    @Test
    void rejectsContentOneAboveMaximumLength() {
        assertThrows(IncompleteResumeException.class, () -> validator.validate(
                new ResumeFile("a.txt", "x".repeat(ResumeValidator.MAX_CONTENT_LENGTH + 1))));
    }
}
