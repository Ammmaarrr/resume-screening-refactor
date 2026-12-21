package com.company.screening.parser;

import com.company.screening.exception.IncompleteResumeException;
import com.company.screening.model.ParsedResume;
import com.company.screening.model.ResumeFile;

/** Turns resume text into structured data. An interface so tests can substitute a double. */
public interface ResumeParser {

    ParsedResume parse(ResumeFile resume) throws IncompleteResumeException;
}
