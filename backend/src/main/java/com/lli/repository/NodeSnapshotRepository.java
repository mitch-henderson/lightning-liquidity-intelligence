package com.lli.repository;

import com.lli.model.NodeSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface NodeSnapshotRepository extends JpaRepository<NodeSnapshot, UUID> {
    Optional<NodeSnapshot> findFirstByNodeIdOrderByTimestampDesc(UUID nodeId);
}
