package com.agent.collectors;


import java.io.*;
import com.agent.metrics.LoadAvgStats;

public class LoadAvgCollector
{
    public static LoadAvgStats getLoadAverages()
    {
        try(BufferedReader br = new BufferedReader(new FileReader("/proc/loadavg")))
        {
            String[] parts = br.readLine().split("\\s+");

            double one = Double.parseDouble(parts[0]);
            double five = Double.parseDouble(parts[1]);
            double fifteen = Double.parseDouble(parts[2]);

            return new LoadAvgStats(one, five, fifteen);
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return new LoadAvgStats(-1, -1, -1);
        }
    }
}