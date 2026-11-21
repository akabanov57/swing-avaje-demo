package com.example.core.model;

public record SystemSummary(
    String environmentName,
    String kernelVersion,
    int activeConnections,
    double memoryUsedGb,
    double memoryTotalGb
) {}
