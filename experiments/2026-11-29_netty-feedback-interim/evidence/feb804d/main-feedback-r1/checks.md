# 跨线程提交定时任务 · main-feedback-r1 · 改码中的性能反馈

同一行的原版与候选版均在这次检查中重新测量。每项读数为两个 JVM fork 的平均。

## 第 1 次检查

本次测量的源码与最终补丁相同。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 192.9058 | 541.2024 | 112.798 | 161.7585 | 161.7832 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 189.3776 | 509.0475 | 88.79624 | 154.5872 | 154.6087 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 611.7049 | 1987.581 | 118.5981 | 101.2181 | 101.2305 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 554.2081 | 1841.37 | 94.57668 | 93.43294 | 93.43294 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 356.0408 | 729.8593 | 161.3204 | 156.6035 | 156.6283 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 候选版 | 367.7534 | 761.782 | 138.4703 | 152.474 | 152.4987 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 49.10733 | 429.7632 | 43.55473 | 158.7038 | 158.7311 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 候选版 | 48.13951 | 421.758 | 43.55468 | 159.0736 | 159.1009 | 0 | 0 | 0 | 0 |

[全部检查的原始数值、逐 fork 结果、回传记录与源码摘要](checks.json) · [最终补丁](final.patch) · [正式终评](official.json)
