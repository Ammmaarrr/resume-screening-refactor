package com.company.screening.model;

import java.util.Locale;

/** Highest education found on a resume, ordered from lowest to highest. */
public enum EducationLevel {
    NONE(0), BACHELORS(5), MASTERS(8), PHD(10);

    private final int pointValue;

    EducationLevel(int points) {
        this.pointValue = points;
    }

    public int points() {
        return pointValue;
    }

    /** Never throws: unknown text means NONE. */
    public static EducationLevel fromText(String text) {
        String t = text.toLowerCase(Locale.ROOT);
        if (t.contains("phd")) {
            return PHD;
        }
        if (t.contains("master")) {
            return MASTERS;
        }
        if (t.contains("bachelor")) {
            return BACHELORS;
        }
        return NONE;
    }
}
