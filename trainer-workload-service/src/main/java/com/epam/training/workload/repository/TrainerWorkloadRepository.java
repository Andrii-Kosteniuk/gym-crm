package com.epam.training.workload.repository;


import com.epam.training.workload.persistence.TrainerWorkloadEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrainerWorkloadRepository extends JpaRepository<TrainerWorkloadEntity, Long> {

    Optional<TrainerWorkloadEntity> findByTrainerUsername(String trainerUsername);

}
