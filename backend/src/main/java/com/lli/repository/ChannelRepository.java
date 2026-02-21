package com.lli.repository;

import com.lli.model.Channel;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChannelRepository extends JpaRepository<Channel, UUID> {
    List<Channel> findByNodeId(UUID nodeId);
    Optional<Channel> findByNodeIdAndChanId(UUID nodeId, String chanId);
}
