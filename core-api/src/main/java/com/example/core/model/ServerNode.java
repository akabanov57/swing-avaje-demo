package com.example.core.model;

public record ServerNode(
    String id,
    String hostname,
    String os,
    String status,
    int cpuLoadPercent
) {}
