package com.lli.repository;

import com.lli.model.Node;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NodeRepository extends JpaRepository<Node, UUID> {
    List<Node> findByAccountId(UUID accountId);
    Optional<Node> findByIdAndAccountId(UUID id, UUID accountId);
}
