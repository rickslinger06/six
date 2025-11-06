package com.six_service_files.monitoring;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

public class ThreadMonitor {
    @Autowired
    private ThreadPoolTaskExecutor executor;

    // Run every 5 seconds
    @Scheduled(fixedRate = 5000)
    public void reportThreadPoolStats() {
        System.out.println("=== Thread Pool Stats ===");
        System.out.println("Active threads: " + executor.getActiveCount());
        System.out.println("Core pool size: " + executor.getCorePoolSize());
        System.out.println("Max pool size: " + executor.getMaxPoolSize());
        System.out.println("Queue size: " + executor.getThreadPoolExecutor().getQueue().size());
        System.out.println("-------------------------");
    }

}
