package com.lli.repository;

import com.lli.model.ChannelSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.UUID;

public interface ChannelSnapshotRepository extends JpaRepository<ChannelSnapshot, UUID> {
    @Query("SELECT cs FROM ChannelSnapshot cs WHERE cs.node.id = :nodeId AND cs.timestamp = " +
           "(SELECT MAX(cs2.timestamp) FROM ChannelSnapshot cs2 WHERE cs2.channel.id = cs.channel.id)")
    List<ChannelSnapshot> findLatestByNodeId(UUID nodeId);

    @Query("SELECT cs FROM ChannelSnapshot cs WHERE cs.channel.id = :channelId ORDER BY cs.timestamp DESC LIMIT 1")
    ChannelSnapshot findLatestByChannelId(UUID channelId);

    List<ChannelSnapshot> findByNodeIdOrderByOpportunityScoreDesc(UUID nodeId);
}
