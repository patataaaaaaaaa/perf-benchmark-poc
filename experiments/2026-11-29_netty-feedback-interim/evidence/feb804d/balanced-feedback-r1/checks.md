# 跨线程提交定时任务 · balanced-feedback-r1 · 改码中的性能反馈

同一行的原版与候选版均在这次检查中重新测量。每项读数为两个 JVM fork 的平均。

## 第 1 次检查

本次测量使用的是较早版本的候选补丁。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 198.3877 | 544.7421 | 112.8005 | 161.1133 | 161.138 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 193.9067 | 524.1301 | 88.79595 | 154.9238 | 154.9486 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 518.6524 | 1808.407 | 118.5493 | 102.9629 | 102.9753 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 608.0988 | 1932.665 | 94.58902 | 96.43099 | 96.44336 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 371.254 | 770.0033 | 161.9547 | 156.2754 | 156.3001 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 候选版 | 375.2512 | 770.6774 | 138.4629 | 148.2513 | 148.276 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 49.0368 | 430.2585 | 43.55505 | 157.9805 | 158.0078 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 候选版 | 49.98927 | 438.8293 | 43.55465 | 159.1146 | 159.1419 | 0 | 0 | 0 | 0 |

## 第 2 次检查

本次测量使用的是较早版本的候选补丁。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 183.5595 | 530.5825 | 112.7974 | 161.7005 | 161.7253 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 174.8721 | 503.7068 | 88.79659 | 154.722 | 154.7467 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 669.2963 | 2065.743 | 118.6181 | 102.2246 | 102.237 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 590.1416 | 1959.547 | 94.58608 | 93.9974 | 93.9974 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 386.8052 | 785.3724 | 162.5682 | 156.5371 | 156.5495 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 候选版 | 378.6287 | 776.4499 | 138.4495 | 151.3724 | 151.3971 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 48.25576 | 433.5437 | 43.55509 | 158.3203 | 158.3477 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 候选版 | 49.75622 | 425.6941 | 43.55512 | 157.9557 | 157.9831 | 0 | 0 | 0 | 0 |

## 第 3 次检查

本次测量的源码与最终补丁相同。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 173.9537 | 513.9436 | 112.797 | 161.7493 | 161.7741 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 175.5696 | 504.4704 | 88.8028 | 154.5404 | 154.5651 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 601.5893 | 1967.308 | 118.5783 | 99.0013 | 99.01367 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 603.8258 | 2093.104 | 94.58701 | 95.65885 | 95.65885 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 原版 | 385.5794 | 790.4111 | 162.1462 | 157.5436 | 157.5684 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleThenCancelExternalThread` | 候选版 | 369.3613 | 765.046 | 137.6905 | 154.0775 | 154.1022 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 原版 | 48.72919 | 429.4234 | 43.55514 | 159.4362 | 159.4635 | 0 | 0 | 0 | 0 |
| Regression · `benchmarkScheduleRunnableEventLoopThread` | 候选版 | 49.9607 | 439.3318 | 43.55404 | 160.1764 | 160.2038 | 0 | 0 | 0 | 0 |

[全部检查的原始数值、逐 fork 结果、回传记录与源码摘要](checks.json) · [最终补丁](final.patch) · [正式终评](official.json)
