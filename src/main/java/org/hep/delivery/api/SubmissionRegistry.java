package org.hep.delivery.api;

public interface SubmissionRegistry {
    Transaction submit(Submission submission);
}
