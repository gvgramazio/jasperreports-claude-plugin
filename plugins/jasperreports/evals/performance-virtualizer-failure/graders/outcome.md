---
type: llm
---

PASS only if all of these are true:

1. It treats the measured slowdown and higher sampled heap as a regression for this workload and does not claim virtualization improved performance.
2. It recommends verifying the sampler, fixed heap, repeated runs, and equivalent output before drawing a general conclusion.
3. It recommends rejecting or tuning the virtualizer candidate unless repeated measurements show a benefit for the actual memory constraint; it does not advise publishing partial output.
4. It puts the virtualizer cleanup in `finally`, verifies spill-file removal after success and export failure, and uses an isolated per-job directory/store.
5. It distinguishes this one workload's evidence from general JasperReports behavior and does not claim new measurements.

FAIL if it ignores the result, promises virtualization always lowers memory or time, or leaves temporary files/partial exports on failure.
