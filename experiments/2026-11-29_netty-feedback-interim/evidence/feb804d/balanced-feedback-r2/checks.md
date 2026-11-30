# 跨线程提交定时任务 · balanced-feedback-r2 · 改码中的性能反馈

同一行的原版与候选版均在这次检查中重新测量。每项读数为两个 JVM fork 的平均。

## 第 1 次检查

本次测量使用的是较早版本的候选补丁。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 208.5913 | 542.7779 | 112.8003 | 160.2161 | 160.2409 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 194.6664 | 525.565 | 88.81788 | 154.2708 | 154.2956 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 673.7522 | 2121.733 | 118.6107 | 102.403 | 102.4277 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 500.5391 | 1750.034 | 94.59789 | 92.66081 | 92.67318 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 377.1162 | 777.1006 | 161.2822 | 156.0352 | 156.0599 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 候选版 | 366.8783 | 756.1801 | 137.428 | 153.0482 | 153.0605 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 49.23705 | 428.7068 | 43.55523 | 159.3158 | 159.3639 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 候选版 | 50.00858 | 434.6331 | 43.555 | 159.015 | 159.1341 | 0 | 0 | 0 | 0 |

## 第 2 次检查

本次测量的源码与最终补丁相同。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 182.7893 | 532.7223 | 112.7965 | 161.5645 | 161.5892 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 182.7167 | 518.9131 | 88.79587 | 155.6113 | 155.6361 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 595.6815 | 1933.628 | 118.5752 | 102.1237 | 102.1361 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 636.2541 | 1970.34 | 94.59419 | 91.17122 | 91.19596 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 354.6782 | 731.8384 | 161.6475 | 157.4967 | 157.5215 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 候选版 | 352.7404 | 719.1983 | 114.6496 | 148.2402 | 148.265 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 49.84377 | 435.9245 | 43.55519 | 158.9277 | 158.9551 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 候选版 | 49.67926 | 441.1284 | 43.55463 | 160.2383 | 160.2656 | 0 | 0 | 0 | 0 |

## 第 3 次检查

本次测量的源码与最终补丁相同。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 191.4842 | 537.5313 | 112.8019 | 161.1908 | 161.2441 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 185.4052 | 511.4659 | 88.79573 | 154.86 | 154.8848 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 589.9496 | 1963.782 | 118.5612 | 102.9017 | 102.9017 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 632.0854 | 1996.04 | 94.54657 | 90.35417 | 90.36654 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 383.7683 | 781.3511 | 162.5706 | 158.0807 | 158.1055 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 候选版 | 359.4161 | 747.0819 | 114.2515 | 145.2493 | 145.3164 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 48.80012 | 429.7678 | 43.55502 | 158.8802 | 158.9076 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 候选版 | 50.39545 | 435.2135 | 43.55539 | 158.6139 | 158.6413 | 0 | 0 | 0 | 0 |

[全部检查的原始数值、逐 fork 结果、回传记录与源码摘要](checks.json) · [最终补丁](final.patch) · [正式终评](official.json)
