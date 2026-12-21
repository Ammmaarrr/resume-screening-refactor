package com.company.screening.audit;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Writes every event to java.util.logging and keeps a copy in memory for inspection and tests. */
public class LoggingAuditTrail implements AuditTrail {

    private static final Logger LOG = Logger.getLogger("resume.audit");
    private final List<String> logLines = new CopyOnWriteArrayList<>();

    @Override
    public void record(String event, String candidateEmail, String detail) {
        String line = event + " | " + candidateEmail + " | " + detail;
        logLines.add(line);
        LOG.log(Level.INFO, line);
    }

    public List<String> entries() {
        return List.copyOf(logLines);
    }
}
