package com.training.gym.exception;

public class WorkloadServiceUnavailableException extends RuntimeException {
    public WorkloadServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
