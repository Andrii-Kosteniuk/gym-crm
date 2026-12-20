package com.training.gym.feign;

import com.training.gym.exception.WorkloadServiceTimeoutException;
import com.training.gym.exception.WorkloadServiceUnavailableException;
import com.training.gym.web.dto.request.TrainerWorkloadRequest;
import feign.FeignException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
@Slf4j
public class TrainerWorkloadService {

    private final TrainerWorkloadClient workloadClient;

    @CircuitBreaker(name = "trainerWorkload", fallbackMethod = "fallback")
    public void sendRequest(TrainerWorkloadRequest request) {
        workloadClient.processWorkload(request);
    }

    private void fallback(TrainerWorkloadRequest request, Throwable exception) {
        log.error("Workload call failed: trainingId={}, exceptionType={}", request.trainingId(), exception.getClass().getName(), exception);

        if (isTimeout(exception)) {
            throw new WorkloadServiceTimeoutException("Trainer workload service did not respond in time", exception);
        }

        if (exception instanceof FeignException.FeignClientException ex) {
            throw ex;
        }

        throw new WorkloadServiceUnavailableException("Trainer workload service temporarily unavailable", exception);
    }

    private boolean isTimeout(Throwable exception) {
        Throwable cause = exception;

        while (cause != null) {
            if (cause instanceof SocketTimeoutException
                    || cause instanceof HttpTimeoutException
                    || cause instanceof TimeoutException
                    || cause instanceof FeignException.GatewayTimeout) {

                return true;
            }

            cause = cause.getCause();
        }

        return false;
    }

}
