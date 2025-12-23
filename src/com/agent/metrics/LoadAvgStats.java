package com.agent.metrics;


public class LoadAvgStats
{
    public double oneMin;
    public double fiveMin;
    public double fifteenMin;

    public LoadAvgStats(double oneMin, double fiveMin, double fifteenMin)
    {
        this.oneMin = oneMin;
        this.fiveMin = fiveMin;
        this.fifteenMin = fifteenMin;
    }
}