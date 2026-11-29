# 查询字符串编码 · main-feedback-r2 · 改码中的性能反馈

同一行的原版与候选版均在这次检查中重新测量。每项读数为两个 JVM fork 的平均。

## 第 1 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 3802.303 | 3812.546 | 7080.003 | 164.4583 | 164.4583 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 2843.19 | 2871.095 | 4272.003 | 163.9349 | 163.9349 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4193.684 | 4188.55 | 8616.004 | 164.8333 | 164.8333 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 2596.038 | 2608.985 | 4312.002 | 164.2839 | 164.3685 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4241.772 | 4250.941 | 12344 | 166.1217 | 166.1217 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 5197.812 | 5209.07 | 12344 | 165.2467 | 165.2467 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 4174.035 | 4166.448 | 6864.004 | 172.2975 | 172.2975 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 2965.228 | 2995.306 | 8384.003 | 175.1621 | 175.1621 | 0 | 0 | 0 | 0 |

## 第 2 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 4039.698 | 4113.634 | 7080.004 | 164.5951 | 164.5951 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 1736.78 | 1745.837 | 4272.002 | 165.3652 | 165.3652 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4207.164 | 4243.339 | 8616.004 | 164.4108 | 164.4108 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 1610.602 | 1630.179 | 4312.001 | 165.4056 | 165.4056 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4688.116 | 4710.078 | 12344 | 165.3444 | 165.3444 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 5947.746 | 6012.688 | 12344.01 | 165.2962 | 165.2962 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3704.244 | 3731.432 | 6864.003 | 169.0605 | 169.0605 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 3014.387 | 3018.849 | 8384.003 | 176.0573 | 176.0573 | 0 | 0 | 0 | 0 |

## 第 3 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 4033.764 | 4092.668 | 7080.004 | 164.5299 | 164.5573 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 1745.443 | 1752.377 | 4272.002 | 165.4186 | 165.4186 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 3830.689 | 3853.106 | 8616.003 | 165.127 | 165.127 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 1491.884 | 1495.356 | 4312.001 | 165.8027 | 165.8027 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4722.981 | 4774.974 | 12344 | 165.2637 | 165.2637 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 4562.236 | 4571.623 | 12344 | 165.4909 | 165.4909 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3113.567 | 3129.197 | 6864.003 | 173.3796 | 173.3796 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 4608.48 | 4650.462 | 6864.004 | 173.3561 | 173.3561 | 0 | 0 | 0 | 0 |

[全部检查的原始数值、逐 fork 结果、回传记录与源码摘要](checks.json) · [最终补丁](final.patch) · [正式终评](official.json)
