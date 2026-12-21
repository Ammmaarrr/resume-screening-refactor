package com.company.screening.model;

import java.util.Objects;

/** An uploaded resume: file name plus extracted text. */
public record ResumeFile(String fileName, String content) {

    public ResumeFile {
        Objects.requireNonNull(fileName, "fileName");
        Objects.requireNonNull(content, "content");
    }
}
