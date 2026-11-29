# 查询字符串编码 · main-feedback-r1 · 改码中的性能反馈

同一行的原版与候选版均在这次检查中重新测量。每项读数为两个 JVM fork 的平均。

## 第 1 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 3814.39 | 3854.328 | 7080.003 | 164.7344 | 164.7344 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 2438.031 | 2451.522 | 4272.002 | 164.3594 | 164.3652 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4192.739 | 4238.309 | 8616.004 | 164.6816 | 164.6816 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 2669.24 | 2685.2 | 4312.002 | 164.3574 | 164.3991 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4692.211 | 4708.238 | 12344 | 165.2663 | 165.2663 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 5052.011 | 5079.654 | 12344 | 165.3516 | 165.3516 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3007.638 | 3042.56 | 6864.003 | 173.5169 | 173.5169 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 2960.081 | 2971.701 | 8384.003 | 173.1549 | 173.1549 | 0 | 0 | 0 | 0 |

## 第 2 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 3811.662 | 3840.006 | 7080.003 | 164.3704 | 164.4271 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 1835.54 | 1865.056 | 4272.002 | 165.8516 | 165.8516 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4202.047 | 4217.001 | 8616.004 | 164.4518 | 164.4518 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 1784.688 | 1798.461 | 4312.002 | 165.2995 | 165.2995 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4687.182 | 4708.506 | 12344 | 165.3835 | 165.3835 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 4890.746 | 4946.801 | 12344 | 164.9518 | 164.9518 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3112.379 | 3114.908 | 6864.003 | 173.0358 | 173.0358 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 4876.219 | 4913.058 | 6864.004 | 171.9987 | 171.9987 | 0 | 0 | 0 | 0 |

## 第 3 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 3815.018 | 3853.162 | 7080.003 | 164.5475 | 164.5475 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 2697.347 | 2685.566 | 4272.002 | 164.2148 | 164.2148 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 3980.122 | 4012.35 | 8616.004 | 165.181 | 165.181 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 2566.245 | 2580.829 | 4312.002 | 164.4414 | 164.4512 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4736.596 | 4790.85 | 12344 | 165.304 | 165.304 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 5365.799 | 5433.123 | 12344 | 165.1797 | 165.1797 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3120.938 | 3150.475 | 6864.003 | 173.8151 | 173.8151 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 2046.707 | 2062.308 | 8384.002 | 175.735 | 175.735 | 0 | 0 | 0 | 0 |

[全部检查的原始数值、逐 fork 结果、回传记录与源码摘要](checks.json) · [最终补丁](final.patch) · [正式终评](official.json)
