package com.training.gym.feign;

import com.training.gym.web.dto.request.TrainerWorkloadRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "workload-service",
        path = "/api/v1/trainer-workloads",
        configuration = TrainerWorkloadFeignConfig.class)
public interface TrainerWorkloadClient {

    @PostMapping
    void processWorkload(@RequestBody TrainerWorkloadRequest request);
}
