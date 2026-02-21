package com.lli.service;

import com.lli.dto.IngestPayload;
import com.lli.model.*;
import com.lli.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class IngestService {
    private final NodeRepository nodeRepo;
    private final ChannelRepository channelRepo;
    private final NodeSnapshotRepository nodeSnapshotRepo;
    private final ChannelSnapshotRepository channelSnapshotRepo;

    public IngestService(NodeRepository nodeRepo, ChannelRepository channelRepo,
                         NodeSnapshotRepository nodeSnapshotRepo, ChannelSnapshotRepository channelSnapshotRepo) {
        this.nodeRepo = nodeRepo;
        this.channelRepo = channelRepo;
        this.nodeSnapshotRepo = nodeSnapshotRepo;
        this.channelSnapshotRepo = channelSnapshotRepo;
    }

    @Transactional
    public void ingest(UUID nodeId, IngestPayload payload) {
        Node node = nodeRepo.findById(nodeId)
                .orElseThrow(() -> new IllegalArgumentException("Node not found"));
        Instant now = Instant.now();

        NodeSnapshot ns = new NodeSnapshot();
        ns.setNode(node);
        ns.setTimestamp(now);
        if (payload.nodeSummary() != null) {
            ns.setTotalCapacity(payload.nodeSummary().totalCapacity());
            ns.setTotalLocalBalance(payload.nodeSummary().totalLocalBalance());
            ns.setTotalRemoteBalance(payload.nodeSummary().totalRemoteBalance());
            ns.setChannelCount(payload.nodeSummary().channelCount());
        }
        if (payload.forwardingStats7d() != null) {
            ns.setForwards7d(payload.forwardingStats7d().totalForwards());
            ns.setFeesEarned7d(payload.forwardingStats7d().totalFeesEarned());
        }
        if (payload.forwardingStats30d() != null) {
            ns.setForwards30d(payload.forwardingStats30d().totalForwards());
            ns.setFeesEarned30d(payload.forwardingStats30d().totalFeesEarned());
        }
        nodeSnapshotRepo.save(ns);

        if (payload.channels() != null) {
            for (var ch : payload.channels()) {
                Channel channel = channelRepo.findByNodeIdAndChanId(nodeId, ch.chanId())
                        .orElseGet(() -> {
                            Channel c = new Channel();
                            c.setNode(node);
                            c.setChanId(ch.chanId());
                            return c;
                        });
                channel.setRemotePubkey(ch.remotePubkey());
                channel.setRemoteAlias(ch.remoteAlias());
                channel.setCapacity(ch.capacity());
                channel.setActive(ch.active());
                channel = channelRepo.save(channel);

                ChannelSnapshot cs = new ChannelSnapshot();
                cs.setChannel(channel);
                cs.setNode(node);
                cs.setTimestamp(now);
                cs.setLocalBalance(ch.localBalance());
                cs.setRemoteBalance(ch.remoteBalance());
                cs.setCapacity(ch.capacity());
                cs.setForwards7d(ch.forwards7d());
                cs.setForwards30d(ch.forwards30d());
                cs.setForwardRevenue7d(ch.forwardRevenue7d());
                cs.setForwardRevenue30d(ch.forwardRevenue30d());
                cs.setFeeRatePpm(ch.feeRatePpm());
                cs.setBaseFeeMsat(ch.baseFeeMsat());
                cs.setFailureRate(ch.failureRate());

                if (ch.capacity() != null && ch.capacity() > 0 && ch.localBalance() != null) {
                    double ratio = Math.abs(0.5 - (double) ch.localBalance() / ch.capacity()) * 2;
                    cs.setImbalanceRatio(ratio);
                }
                channelSnapshotRepo.save(cs);
            }
        }
    }
}
