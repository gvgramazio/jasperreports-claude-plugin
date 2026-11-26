---
max_turns: 6
timeout_seconds: 120
allowed_tools: [Read, Glob, Grep, Skill]
tags: [non-trigger, "skill:debug"]
---

A plain Java 17 word-count command-line tool has no reporting dependencies.
`String label = null; label.trim();` throws NullPointerException.
Explain the cause and propose the smallest change if a null label should be
displayed as an empty string. No code execution is available.
