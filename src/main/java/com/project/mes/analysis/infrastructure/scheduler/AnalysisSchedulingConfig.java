package com.project.mes.analysis.infrastructure.scheduler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

@Configuration(proxyBeanMethods = false)
public class AnalysisSchedulingConfig {

    @Bean
    ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setThreadNamePrefix("simulation-");
        return scheduler;
    }

    @Bean
    ThreadPoolTaskScheduler analysisTaskScheduler() {
        // Python 실행을 기다리는 동안 생산·센서 스케줄러의 스레드를 점유하지 않는다.
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setThreadNamePrefix("analysis-");
        return scheduler;
    }
}
