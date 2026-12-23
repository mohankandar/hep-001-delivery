package org.hep.delivery.api;

public interface CompletionCallback {
    boolean notifyCompletion(Status terminal);
}
