package com.agent.metrics;

public class MemoryStats
{
    public long totalKB;
    public long usedKB;
    public double usedPercent;

    public MemoryStats(long totalKB, long usedKB, double usedPercent)
    {
        this.totalKB = totalKB;
        this.usedKB = usedKB;
        this.usedPercent = usedPercent;
    }
}