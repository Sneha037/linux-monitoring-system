package com.agent.collectors;

import java.io.*;
import com.agent.metrics.CpuStats;

public class CpuCollector
{
    private static long prevIdle = 0;
    private static long prevTotal = 0;

    public static CpuStats getCpuStats()
    {
        try(BufferedReader br = new BufferedReader(new FileReader("/proc/stat")))
        {
            String line = br.readLine();

            String tokens[] = line.trim().split("\\s+");

            long user = Long.parseLong(tokens[1]);
            long nice = Long.parseLong(tokens[2]);
            long system = Long.parseLong(tokens[3]);
            long idle = Long.parseLong(tokens[4]);
            long iowait = Long.parseLong(tokens[5]);
            long irq = Long.parseLong(tokens[6]);
            long softirq = Long.parseLong(tokens[7]);

            long idleAll = idle + iowait;
            long nonidle = user + nice + system + irq + softirq;
            long total = idleAll + nonidle;

            long totalDiff = total - prevTotal;
            long idleDiff = total - prevIdle;

            prevTotal = total;
            prevIdle = idleAll;

            double cpuPercent = (1.0 - (idleDiff * 1.0 / totalDiff)) * 100.0;

            return new CpuStats(cpuPercent);
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return new CpuStats(-1);
        }
    }
}