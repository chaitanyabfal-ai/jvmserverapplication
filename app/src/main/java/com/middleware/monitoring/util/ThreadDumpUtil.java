package com.middleware.monitoring.util;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadInfo;
import java.lang.management.ThreadMXBean;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class ThreadDumpUtil {

    private ThreadDumpUtil() {
    }

    public static Map<String, Object> snapshot() {
        ThreadMXBean bean = ManagementFactory.getThreadMXBean();

        Map<String, Integer> histogram = new LinkedHashMap<>();
        List<Map<String, Object>> blockedThreads = new ArrayList<>();

        long[] allIds = bean.getAllThreadIds();
        ThreadInfo[] infos = bean.getThreadInfo(allIds, true, true);
        for (ThreadInfo info : infos) {
            if (info == null) {
                continue;
            }
            String state = info.getThreadState().name();
            histogram.merge(state, 1, Integer::sum);
            if (info.getThreadState() == Thread.State.BLOCKED) {
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("id", info.getThreadId());
                entry.put("name", info.getThreadName());
                entry.put("lockName", info.getLockName());
                entry.put("lockOwnerId", info.getLockOwnerId());
                entry.put("lockOwnerName", info.getLockOwnerName());
                entry.put("suspended", info.isSuspended());
                entry.put("inNative", info.isInNative());
                blockedThreads.add(entry);
            }
        }

        long[] deadlocked = bean.findDeadlockedThreads();
        List<String> deadlockNames = new ArrayList<>();
        if (deadlocked != null) {
            for (ThreadInfo info : bean.getThreadInfo(deadlocked)) {
                deadlockNames.add(info.getThreadName());
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("threadCount", bean.getThreadCount());
        result.put("daemonThreadCount", bean.getDaemonThreadCount());
        result.put("peakThreadCount", bean.getPeakThreadCount());
        result.put("totalStartedThreadCount", bean.getTotalStartedThreadCount());
        result.put("stateHistogram", histogram);
        result.put("blockedThreadCount", blockedThreads.size());
        result.put("blockedThreads", blockedThreads);
        result.put("deadlocked", !deadlockNames.isEmpty());
        result.put("deadlockedThreads", deadlockNames);
        return result;
    }
}
