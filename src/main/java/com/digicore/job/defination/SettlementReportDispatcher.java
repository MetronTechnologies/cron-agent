package com.digicore.job.defination;

import com.digicore.job.implementation.SettlementReportDispatcherImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class SettlementReportDispatcher {

    private final SettlementReportDispatcherImpl settlementReportDispatcherImpl;

    @Value("${cron.dispatcher.settlement}")
    private String settlementDispatcherCronExpression;

    @Scheduled(cron = "${cron.dispatcher.settlement}")
    public void settlementReportDispatcherScheduler() {
        log.info("Triggering job with cron: {}", settlementDispatcherCronExpression);
        settlementReportDispatcherImpl.dispatchSettlementReport();
    }

}
