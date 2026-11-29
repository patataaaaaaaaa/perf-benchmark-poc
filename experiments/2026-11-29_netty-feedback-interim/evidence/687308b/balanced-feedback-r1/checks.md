# 查询字符串编码 · balanced-feedback-r1 · 改码中的性能反馈

同一行的原版与候选版均在这次检查中重新测量。每项读数为两个 JVM fork 的平均。

## 第 1 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 3821.199 | 3815.85 | 7080.003 | 164.9544 | 164.9544 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 2705.785 | 2705.317 | 4272.002 | 164.0007 | 164.028 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4200.551 | 4234.717 | 8616.004 | 164.5742 | 164.5742 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 2808.506 | 2822.525 | 4312.002 | 164.4525 | 164.4525 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4693.488 | 4732.571 | 12344 | 165.7415 | 165.7415 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 5979.685 | 6029.054 | 12344.01 | 165.4694 | 165.4694 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3111.549 | 3121.526 | 6864.003 | 171.6927 | 171.6927 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 2930.926 | 2922.441 | 8384.003 | 171.431 | 171.431 | 0 | 0 | 0 | 0 |

## 第 2 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 3603.355 | 3612.077 | 7080.003 | 164.6979 | 164.6979 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 1884.625 | 1907.884 | 4272.002 | 165.6523 | 165.6523 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4201.247 | 4224.191 | 8616.004 | 164.7233 | 164.7233 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 1640.548 | 1652.968 | 4312.001 | 165.4857 | 165.4857 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4677.065 | 4720.016 | 12344 | 165.4303 | 165.4303 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 4695.031 | 4699.399 | 12344 | 165.5632 | 165.5632 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 4183.036 | 4211.219 | 6864.004 | 172.2487 | 172.2487 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 4405.337 | 4403.642 | 6864.004 | 174.9551 | 174.9551 | 0 | 0 | 0 | 0 |

## 第 3 次检查

本次测量的源码与最终补丁相同。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 4037.111 | 4049.785 | 7080.004 | 164.4023 | 164.4023 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 1614.459 | 1618.839 | 4272.001 | 165.444 | 165.444 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4205.142 | 4215.254 | 8616.004 | 164.6706 | 164.6706 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 1625.336 | 1639.325 | 4312.001 | 165.5501 | 165.5501 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4489.568 | 4506.644 | 12344 | 165.5352 | 165.5352 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 4684.6 | 4699.086 | 12344 | 165.6348 | 165.6348 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3596.77 | 3600.434 | 6864.003 | 172.4798 | 172.4798 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 3580.158 | 3595.746 | 6864.003 | 175.0085 | 175.0085 | 0 | 0 | 0 | 0 |

[全部检查的原始数值、逐 fork 结果、回传记录与源码摘要](checks.json) · [最终补丁](final.patch) · [正式终评](official.json)
