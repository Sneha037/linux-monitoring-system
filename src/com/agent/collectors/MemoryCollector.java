package com.agent.collectors;


import java.io.*;
import com.agent.metrics.MemoryStats;

public class MemoryCollector
{
    public static MemoryStats getMemoryStats()
    {
        long total = 0;
        long available = 0;

        try(BufferedReader br = new BufferedReader(new FileReader("/proc/meminfo")))
        {
            String line;

            while((line = br.readLine()) != null)
            {
                if(line.startsWith("MemTotal"))
                {
                    total = Long.parseLong(line.replaceAll("\\D+", ""));
                }

                if(line.startsWith("MemAvailable"))
                {
                    available = Long.parseLong(line.replaceAll("\\D+", ""));
                }
            }

            long used = total - available;
            double percent = (used * 100.0)/total;

            return new MemoryStats(total, used, percent);
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return new MemoryStats(0, 0, -1);
        }
    }
}