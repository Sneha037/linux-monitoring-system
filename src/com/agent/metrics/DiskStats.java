package com.agent.metrics;


public class DiskStats
{
    public long readKB;
    public long writeKB;

    public DiskStats(long readKB, long writeKB)
    {
        this.readKB = readKB;
        this.writeKB = writeKB;
    }
}