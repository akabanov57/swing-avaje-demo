package com.example.core.internal;

import com.example.core.model.SystemSummary;
import com.example.core.service.DiagnosticsService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.ExecutorService;

@Singleton
final class DiagnosticsServiceImpl implements DiagnosticsService {

  private static final double BYTES_IN_GB = 1024.0 * 1024.0 * 1024.0;

  DiagnosticsServiceImpl() {
  }

  @Override
  public SystemSummary fetchDiagnostics() {
    // 1. Проверяем прерывание перед сбором сетевой информации
    //checkInterrupted();
    String hostInfo = resolveHostEnvironment();

    // 2. Собираем информацию об ОС и архитектуре
    //checkInterrupted();
    OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
    String osDetails = String.format(
        "%s %s (%s, ядра: %d)",
        osBean.getName(),
        osBean.getVersion(),
        osBean.getArch(),
        osBean.getAvailableProcessors()
    );

    // 3. Получаем количество активных потоков JVM (вместо фиктивных соединений)
    //checkInterrupted();
    int activeThreads = ManagementFactory.getThreadMXBean().getThreadCount();

    // 4. Получаем реальное потребление памяти Heap + Non-Heap (или физической RAM через Sun MXBean)
    //checkInterrupted();
    MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
    long usedBytes = memoryBean.getHeapMemoryUsage().getUsed()
        + memoryBean.getNonHeapMemoryUsage().getUsed();
    long maxBytes = memoryBean.getHeapMemoryUsage().getMax();

    // Если максимальный лимит не задан (-1), берём зарезервированную (committed) память
    if (maxBytes <= 0) {
      maxBytes = memoryBean.getHeapMemoryUsage().getCommitted()
          + memoryBean.getNonHeapMemoryUsage().getCommitted();
    }

    double usedGb = usedBytes / BYTES_IN_GB;
    double totalGb = maxBytes / BYTES_IN_GB;

    return new SystemSummary(
        hostInfo,
        osDetails,
        activeThreads,
        usedGb,
        totalGb
    );
  }

  private String resolveHostEnvironment() {
    try {
      InetAddress localHost = InetAddress.getLocalHost();
      return localHost.getHostName() + " (" + localHost.getHostAddress() + ")";
    } catch (UnknownHostException e) {
      return "localhost (Java " + Runtime.version() + ")";
    }
  }

}
