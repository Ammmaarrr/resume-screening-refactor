package com.company.screening.audit;

/** Records what happened to each application. */
public interface AuditTrail {

    void record(String event, String candidateEmail, String detail);
}
