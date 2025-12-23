package com.agent.server;

import com.agent.collectors.*;
import com.agent.metrics.*;


import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

public class MetricsHttpServer
{
    private static final int PORT = 8000;
    private static final int BACKLOG = 0;
    private static final long cacheMs = 1000L;

    private static volatile String cachedJson = null;
    private static volatile long cachedAt = 0L;

    private static DiskStats prevDisk = null;
    private static NetworkStats prevNet = null;
    private static long prevTimeMs = 0L;

    public static void main(String[] args) throws Exception
    {
        prevDisk = DiskCollector.getDiskStats();
        prevNet = NetworkCollector.getNetworkStats();
        prevTimeMs = System.currentTimeMillis();

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), BACKLOG);
        server.createContext("/metric", new MetricsHandler());
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();

       
    }

    static class MetricsHandler implements HttpHandler
    {
        public void handle(HttpExchange exchange) throws IOException
        {
            if(!"GET".equalsIgnoreCase(exchange.getRequestMethod()))
            {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            try{
                String json = getCachedMetricsJson();

                byte[] resp = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
                exchange.sendResponseHeaders(200, resp.length);

                try(OutputStream os = exchange.getResponseBody())
                {
                    os.write(resp);
                }
            }
            catch(Exception e)
            {
                e.printStackTrace();
                exchange.sendResponseHeaders(500, -1);
            }
        }
    }

    private static synchronized String getCachedMetricsJson()
    {
        long now = System.currentTimeMillis();

        if(cachedJson != null && (now-cachedAt) < cacheMs)
           return cachedJson;

        CpuStats cpu = CpuCollector.getCpuStats();
        MemoryStats mem = MemoryCollector.getMemoryStats();
        LoadAvgStats load = LoadAvgCollector.getLoadAverages();

        DiskStats currDisk = DiskCollector.getDiskStats();
        NetworkStats currNet = NetworkCollector.getNetworkStats();

        double elapsedSec = (now - prevTimeMs)/ 1000.0;
        if(elapsedSec <= 0)
          elapsedSec = 1.0;

        double diskReadKBps = currDisk.readKB/elapsedSec;
        double diskWriteKBps = currDisk.writeKB/elapsedSec;

        if(prevDisk != null)
        {
             diskReadKBps =( currDisk.readKB - prevDisk.readKB)/elapsedSec;
          diskWriteKBps =( currDisk.writeKB - prevDisk.writeKB)/elapsedSec;
        }

        double netRxKBps =( currNet.rxBytes/1024.0)/elapsedSec;
        double netTxKBps = (currNet.txBytes/1024.0)/elapsedSec;

        if(prevNet != null)
        {
            netRxKBps =( ( currNet.rxBytes - prevNet.rxBytes)/1024.0)/elapsedSec;
            netTxKBps = ( ( currNet.txBytes - prevNet.txBytes)/1024.0)/elapsedSec;
        }

        long timestampMs = now;
        StringBuilder sb = new StringBuilder(512);
        sb.append("{");
        sb.append("\"timestamp_ms\":").append(timestampMs).append(',');
        sb.append("\"cpu_percent\":").append(formatDouble(cpu.usagePercent)).append(',');
        sb.append("\"memory_percent\":").append(formatDouble(mem.usedPercent)).append(',');
        sb.append("\"load\":").append(formatDouble(load.oneMin)).append(',');
        sb.append("\"disk_read_kbps\":").append(formatDouble(diskReadKBps)).append(',');
        sb.append("\"disk_write_kbps\":").append(formatDouble(diskWriteKBps)).append(',');
        sb.append("\"net_rx_kbps\":").append(formatDouble(netRxKBps)).append(',');
        sb.append("\"net_tx_kbps\":").append(formatDouble(netTxKBps));
        sb.append("}");

        

        cachedJson = sb.toString();
        cachedAt = now;

        prevDisk = currDisk;
        prevNet = currNet;
        prevTimeMs = now;

        return cachedJson;
    }

    private static String formatDouble(double w)
    {
        if(Double.isNaN(w) || Double.isInfinite(w))
           return "null";

        return String.format("%.2f", w);
    }
}