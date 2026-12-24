package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.MDC;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

public class DriverFactoryParallelSmokeTest {
    @Test(groups = {"smoke", "parallel-smoke"}, timeOut = 180_000)
    public void createsIndependentThreadLocalSessionsWithUniquePerWorkerData() throws Exception {
        int threadCount = configuredThreadCount();
        ExecutorService workers = Executors.newFixedThreadPool(threadCount);
        CountDownLatch allSessionsStarted = new CountDownLatch(threadCount);
        CountDownLatch releaseWorkers = new CountDownLatch(1);
        Set<String> sessionIds = java.util.concurrent.ConcurrentHashMap.newKeySet();
        Set<String> workerData = java.util.concurrent.ConcurrentHashMap.newKeySet();
        List<Future<?>> results = new ArrayList<>();

        try {
            for (int i = 0; i < threadCount; i++) {
                results.add(workers.submit(() -> {
                    WebDriver driver = DriverFactory.startDriver();
                    try {
                        ReportingListener.recordBrowserContext(driver);
                        assertThat(MDC.get("browser")).isNotBlank();
                        assertThat(DriverFactory.getDriver()).isSameAs(driver);
                        assertThat(sessionIds.add(((RemoteWebDriver) driver).getSessionId().toString())).isTrue();
                        assertThat(workerData.add(UUID.randomUUID().toString())).isTrue();
                        allSessionsStarted.countDown();
                        assertThat(releaseWorkers.await(60, TimeUnit.SECONDS)).isTrue();
                    } finally {
                        try {
                            DriverFactory.quitDriver();
                        } finally {
                            MDC.remove("browser");
                        }
                    }
                    assertThat(DriverFactory.getDriver()).isNull();
                    return null;
                }));
            }

            assertThat(allSessionsStarted.await(60, TimeUnit.SECONDS))
                    .as("every worker starts an independent browser session")
                    .isTrue();
            releaseWorkers.countDown();
            for (Future<?> result : results) {
                result.get(60, TimeUnit.SECONDS);
            }
        } finally {
            releaseWorkers.countDown();
            workers.shutdownNow();
            assertThat(workers.awaitTermination(30, TimeUnit.SECONDS)).isTrue();
        }

        assertThat(DriverFactory.getDriver()).isNull();
        assertThat(sessionIds).hasSize(threadCount);
        assertThat(workerData).hasSize(threadCount);
    }

    private static int configuredThreadCount() {
        String value = System.getProperty("test.threadCount");
        if (value == null || value.isBlank()) {
            value = System.getenv("TEST_THREAD_COUNT");
        }
        if (value == null || value.isBlank()) {
            return 2;
        }

        try {
            int threadCount = Integer.parseInt(value.trim());
            if (threadCount >= 2 && threadCount <= 4) {
                return threadCount;
            }
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("test.threadCount must be an integer from 2 through 4", exception);
        }
        throw new IllegalArgumentException("test.threadCount must be an integer from 2 through 4");
    }
}
