package com.agent.metrics;

public class NetworkStats
{
    public long rxBytes;
    public long txBytes;

    public NetworkStats(long rxBytes, long txBytes)
    {
        this.rxBytes = rxBytes;
        this.txBytes = txBytes;
    }
}