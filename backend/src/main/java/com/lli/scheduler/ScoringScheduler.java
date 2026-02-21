package com.lli.scheduler;

import com.lli.service.AlertService;
import com.lli.service.ScoringService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScoringScheduler {
    private final ScoringService scoringService;
    private final AlertService alertService;

    public ScoringScheduler(ScoringService scoringService, AlertService alertService) {
        this.scoringService = scoringService;
        this.alertService = alertService;
    }

    @Scheduled(fixedRate = 3600000)
    public void runScoring() {
        scoringService.computeScoresForAllNodes();
        alertService.evaluateAlerts();
    }
}
