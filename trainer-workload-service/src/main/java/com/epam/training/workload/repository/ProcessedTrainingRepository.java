package com.epam.training.workload.repository;

import com.epam.training.workload.persistence.ProcessedTrainingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProcessedTrainingRepository extends JpaRepository<ProcessedTrainingEntity, Long> {

    Optional<ProcessedTrainingEntity> findByTrainingId(Long trainingId);
}
