package com.example.core.internal;

import com.example.core.model.SystemSummary;
import com.example.core.service.DiagnosticsService;
import jakarta.inject.Singleton;

@Singleton
final class DiagnosticsServiceImpl implements DiagnosticsService {

  @Override
  public SystemSummary fetchDiagnostics() {
    return new SystemSummary(
        "Production Cluster EU",
        "Linux 6.12.0-generic (Wayland / XWayland)",
        1428,
        18.4,
        64.0
    );
  }
}
