package com.example.threadpooldemo.config;

import java.util.concurrent.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RetryConfig {

	@Value("${retry.maxAttempts:3}")
	private int maxAttempts;

	@Value("${retry.delayMillis:1000}")
	private long retryDelayMillis;

	@Bean
	public ExecutorService taskExecutor() {
		return Executors.newFixedThreadPool(4);
	}

	public int getMaxAttempts() {
		return maxAttempts;
	}

	public long getRetryDelayMillis() {
		return retryDelayMillis;
	}
}
