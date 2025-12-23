package com.agent.collectors;


import java.io.*;
import com.agent.metrics.DiskStats;

public class DiskCollector
{
    public static DiskStats getDiskStats()
    {
        long readSectors = 0;
        long writeSectors = 0;

        try(BufferedReader br = new BufferedReader(new FileReader("/proc/diskstats")))
        {
            String line;

            while((line = br.readLine()) != null)
            {
                String[] parts = line.trim().split("\\s+");

                if(parts.length < 14)
                  continue;

                String disk = parts[2];

                if(disk.startsWith("loop") || disk.startsWith("ram") 
                || disk.matches(".*\\d"))
                  continue;

                long reads = Long.parseLong(parts[5]);
                long writes = Long.parseLong(parts[9]);

                readSectors+= reads;
                writeSectors+= writes;
            }
            
            long readKB = readSectors/2;
            long writeKB = writeSectors/2;

            return new DiskStats(readKB, writeKB);
        }
        catch(Exception e)
        {
            e.printStackTrace();
            return new DiskStats(-1, -1);
        }
    }
}