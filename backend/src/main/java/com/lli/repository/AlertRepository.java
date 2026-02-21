package com.lli.repository;

import com.lli.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.UUID;

public interface AlertRepository extends JpaRepository<Alert, UUID> {
    List<Alert> findByNodeIdOrderByCreatedAtDesc(UUID nodeId);
    List<Alert> findByNodeIdAndResolvedFalseOrderByCreatedAtDesc(UUID nodeId);
}
