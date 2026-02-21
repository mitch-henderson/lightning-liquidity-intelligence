package com.lli.repository;

import com.lli.model.RebalancePlan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RebalancePlanRepository extends JpaRepository<RebalancePlan, UUID> {
    List<RebalancePlan> findByNodeIdOrderByCreatedAtDesc(UUID nodeId);
    Optional<RebalancePlan> findByIdAndNodeId(UUID id, UUID nodeId);
}
