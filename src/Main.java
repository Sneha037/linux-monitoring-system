import java.io.*;
import java.util.List;
//import java.nio.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class Main
{
    public static void main(String[] args)
    {
        /*stem.out.println("Java Linux Metrics Collector Started!");

        DiskStats prev = getDiskStats();

        NetworkStats prevNet = getNetworkStats();

        while(true)
        {
            double cpu = getCpuUsage();
            double mem = getMemoryUsage();
            double loadavg = getLoadAverage();


            //System.out.println("CPU: " + cpu + "% | Memory: " + mem + "%");
            System.out.printf("CPU: %.2f%% | MEM: %.2f%% | LOAD: %.2f%n", cpu, mem, loadavg);

            try
            {
                Thread.sleep(1000);

                DiskStats curr = getDiskStats();

                NetworkStats currNet = getNetworkStats();

                long readDelta = curr.readKB - prev.readKB;
                long writeDelta = curr.writeKB - prev.writeKB;

                long rxDelta = currNet.rxKB - prevNet.rxKB;
                long txDelta = currNet.txKB - prevNet.txKB;

                System.out.printf("Disk Read KB/s: %d | Disk Write KB/s: %d\n", readDelta, writeDelta);

                System.out.printf("Network RX: %d | Network TX: %d\n", rxDelta, txDelta);

                prev = curr;
            }
            catch(InterruptedException e)
            {
                e.printStackTrace();
            }
        }
    }

    public static class DiskStats
    {
        long readKB;
        long writeKB;
    }

    public static DiskStats getDiskStats()
    {
        DiskStats stats = new DiskStats();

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
                || disk.startsWith("dm") || disk.startsWith("md"))
                {
                    continue;
                }

                long sectorsRead = Long.parseLong(parts[5]);
                long sectorsWrite = Long.parseLong(parts[9]);

                // 1 sector = 512 KB = 0.5 KB

                stats.readKB+= sectorsRead/2;
                stats.writeKB+= sectorsWrite/2;;
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return stats;
    }

    public static class NetworkStats
    {
        long rxKB; // total received KB since boot
        long txKB; // total transmitted KB since boot
    }

    public static NetworkStats getNetworkStats()
    {
        NetworkStats stats = new NetworkStats();

        try(BufferedReader br = new BufferedReader(new FileReader("/proc/net/dev")))
        {
            String line;

            while((line = br.readLine()) != null)
            {
                line = line.trim();

                if(!line.contains(":"))
                   continue;

                String[] parts = line.split(":");
                String iface = parts[0].trim();
                String[] data = parts[1].trim().split("\\s+");

                if(iface.equals("lo"))
                  continue;

                long rxBytes = Long.parseLong(data[0]);
                long txBytes = Long.parseLong(data[8]);

                stats.rxKB+= rxBytes/1024;
                stats.txKB+= txBytes/1024;
            }
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

        return stats;
    }

        public static double getCpuUsage()
        {
            try(BufferedReader br = new BufferedReader(new FileReader("/proc/stat")))
            {
                String line = br.readLine();
                String[] tokens = line.trim().split("\\s+");
                long user = Long.parseLong(tokens[1]);
                long nice = Long.parseLong(tokens[2]);
                long system = Long.parseLong(tokens[3]);
                long idle = Long.parseLong(tokens[4]);
                long total = user + nice + system + idle;
                return (100.0 * (total -idle)/total);
            }
            catch(Exception e)
            {
                e.printStackTrace();
                return -1;
            }
        }

        public static double getMemoryUsage()
        {
            try(BufferedReader br = new BufferedReader(new FileReader("/proc/meminfo")))
            {
                long total = 0;
                long free = 0;
                String line;
                while((line = br.readLine()) != null)
                {
                    if(line.startsWith("MemTotal:"))
                    {
                        total = Long.parseLong(line.replaceAll("\\D+", ""));
                    }
                    else if(line.startsWith("MemAvailable:"))
                    {
                        free = Long.parseLong(line.replaceAll("\\D+", ""));
                        break;
                    }
                }
                return (100.0 * (total - free)/total);
            }
            catch(Exception e)
            {
                e.printStackTrace();
                return -1;
            }
        }

        public static double getLoadAverage()
        {
            try{
               List<String> lines = Files.readAllLines(Paths.get("/proc/loadavg"));

               if(lines.isEmpty())
                   return -1;

               String[] parts = lines.get(0).split(" ");

               // The first value is the 1-minute load average
               return Double.parseDouble(parts[0]);
            }
            catch(Exception e)
            {
                e.printStackTrace();
                return -1;
            }
        }

        public static class Metrics{
            public 
        }

        */
}