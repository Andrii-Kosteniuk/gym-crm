package com.training.gym.exception;

public class WorkloadServiceTimeoutException extends RuntimeException{
    public WorkloadServiceTimeoutException(String message, Throwable cause) {
        super(message, cause);
    }
}
