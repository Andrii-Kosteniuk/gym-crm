package com.training.gym.feign;

import com.training.gym.exception.WorkloadServiceUnavailableException;
import com.training.gym.web.dto.request.TrainerWorkloadRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
        log.error("Workload call failed: trainingId={}, exceptionType={}",
                request.trainingId(), exception.getClass().getName(), exception);

        throw new WorkloadServiceUnavailableException("Trainer workload service temporarily unavailable", exception);
    }
}
