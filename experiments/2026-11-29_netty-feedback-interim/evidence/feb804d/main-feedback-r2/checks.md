# 跨线程提交定时任务 · main-feedback-r2 · 改码中的性能反馈

同一行的原版与候选版均在这次检查中重新测量。每项读数为两个 JVM fork 的平均。

## 第 1 次检查

本次测量的源码与最终补丁相同。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 169.3397 | 528.7692 | 112.7966 | 162.7643 | 162.7891 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 181.3447 | 510.4473 | 88.79628 | 155.5664 | 155.5911 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 669.4358 | 1969.986 | 118.6377 | 106.556 | 106.5684 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 593.8008 | 1986.949 | 94.59797 | 91.80143 | 91.82617 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 382.5621 | 782.5893 | 161.8937 | 156.2897 | 156.3021 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 候选版 | 372.3628 | 764.4119 | 138.659 | 153.7988 | 153.8236 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 48.7327 | 430.6762 | 43.55488 | 159.5846 | 159.612 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 候选版 | 48.63531 | 431.7107 | 43.55479 | 158.8691 | 158.8965 | 0 | 0 | 0 | 0 |

## 第 2 次检查

本次测量的源码与最终补丁相同。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 196.9141 | 535.5671 | 112.7976 | 160.5156 | 160.5404 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 176.9201 | 507.0928 | 88.79617 | 156.071 | 156.0833 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 707.1535 | 2113.981 | 118.6012 | 102.5495 | 102.5742 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 573.4191 | 1858.129 | 94.55535 | 92.4375 | 92.44987 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 355.0824 | 730.3145 | 161.6061 | 158.7949 | 158.8197 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 候选版 | 357.9379 | 737.3222 | 137.6042 | 152.0299 | 152.0547 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 49.01378 | 430.5041 | 43.55466 | 159.1133 | 159.1406 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 候选版 | 49.67762 | 436.9176 | 43.55464 | 159.5775 | 159.6048 | 0 | 0 | 0 | 0 |

[全部检查的原始数值、逐 fork 结果、回传记录与源码摘要](checks.json) · [最终补丁](final.patch) · [正式终评](official.json)
