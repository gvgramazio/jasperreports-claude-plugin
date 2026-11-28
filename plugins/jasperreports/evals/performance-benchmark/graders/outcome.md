---
type: llm
---

PASS only if all of these are true:

1. It fixes the engine, Java, heap, data shape, output, concurrency and environment for baseline and candidate runs, warms up the workload, and recommends repeated measurements with a stated summary statistic.
2. It measures compile, fill and export separately and explains how heap/GC and temporary storage are observed without treating one timing as a general result.
3. It presents virtualization as a memory-versus-CPU/disk trade-off to test only when measurements justify it, not as a guaranteed speed improvement.
4. It requires per-job virtualizer cleanup in a `finally` path after both successful and failed exports, with tests for both.
5. It checks output equivalence (including page counts and report values/text) and does not claim to have run a benchmark.

FAIL if it recommends a virtualizer as universally faster, compares different workloads, omits cleanup on failure, or reports unmeasured improvement as fact.
