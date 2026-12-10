# Thread Dump Analysis

How to capture and read `jstack` output. Automate with `scripts/thread-dump-analysis.sh <pid>`.

## 1. Capture

```bash
jstack <pid> > threaddump-$(date +%Y%m%d-%H%M%S).txt
# repeat 3 times, 10 s apart, to distinguish transient BLOCKED from stuck threads
```

`/api/threads` gives the same data as JSON (state histogram, blocked list, deadlock flag).

## 2. Thread states

`RUNNABLE`, `BLOCKED` (waiting on a monitor), `WAITING` / `TIMED_WAITING` (park/ sleep), `NEW`, `TERMINATED`.

## 3. Deadlock check

Look for `Found N deadlock.` in the dump, or `deadlocked: true` in `/api/threads`. A deadlock is a **P1**: threads hold each other's locks in a cycle. The dump shows `Found one Java-level deadlock` with the lock/owner chain — that chain is the fix target.

## 4. Blocked-thread triage

1. Count BLOCKED threads across 3 dumps; > 25 sustained = critical.
2. Group blocked threads by `lockName` — one hot lock = contention bottleneck.
3. Cross-reference the lock owner (`lockOwnerName`) — is it stuck in DB I/O, a slow API, or another lock?
4. In this app, watch for blocks on HikariCP `ProxyConnection` — pool exhaustion shows up as many threads BLOCKED awaiting a connection.
