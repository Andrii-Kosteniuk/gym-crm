package com.training.gym.exception;

public class WorkloadServiceUnavailableException extends RuntimeException {
    public WorkloadServiceUnavailableException(String message, Throwable exception) {
        super(message);
    }
}
