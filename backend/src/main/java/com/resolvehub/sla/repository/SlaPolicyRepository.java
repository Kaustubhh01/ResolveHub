package com.resolvehub.sla.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.resolvehub.sla.entity.Priority;
import com.resolvehub.sla.entity.SlaPolicy;

public interface SlaPolicyRepository
        extends JpaRepository<SlaPolicy, Long> {

    Optional<SlaPolicy> findByPriority(Priority priority);

    List<SlaPolicy> findAllByOrderByPriorityAsc();

}