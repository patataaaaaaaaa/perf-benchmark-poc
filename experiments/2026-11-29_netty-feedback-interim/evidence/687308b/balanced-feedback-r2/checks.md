# 查询字符串编码 · balanced-feedback-r2 · 改码中的性能反馈

同一行的原版与候选版均在这次检查中重新测量。每项读数为两个 JVM fork 的平均。

## 第 1 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 4033.801 | 4072.92 | 7080.004 | 164.8158 | 164.8255 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 2487.494 | 2493.235 | 4272.002 | 164.3027 | 164.3073 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 4212.159 | 4242.432 | 8616.004 | 164.7259 | 164.7259 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 2763.616 | 2785.486 | 4312.002 | 164.082 | 164.0905 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4442.693 | 4495.44 | 12344 | 166.3438 | 166.3438 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 5063.286 | 5066.513 | 12344 | 165.724 | 165.724 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3594.583 | 3630.68 | 6864.003 | 172.3952 | 172.3952 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 3094.834 | 3108.611 | 8384.003 | 174.8262 | 174.8262 | 0 | 0 | 0 | 0 |

## 第 2 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 4033.957 | 4080.257 | 7080.004 | 164.6855 | 164.6855 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 1745.882 | 1740.655 | 4272.002 | 165.4499 | 165.4499 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 3846.672 | 3875.933 | 8616.003 | 165.1113 | 165.1113 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 1580.465 | 1581.971 | 4312.001 | 165.5117 | 165.5117 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4695.051 | 4725.667 | 12344 | 165.0736 | 165.0736 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 4438.35 | 4464.313 | 12344 | 165.6634 | 165.6634 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3023.359 | 3020.957 | 6864.003 | 173.3698 | 173.3698 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 4776.002 | 4779.518 | 6864.004 | 171.5254 | 171.5254 | 0 | 0 | 0 | 0 |

## 第 3 次检查

本次测量后，Agent 定稿的是另一份源码。

| 场景 | 版本 | 耗时 ns/op | CPU ns/op | 堆分配 B/op | RSS MiB | 高水位 MiB | 存储读 B/op | 存储写 B/op | 网络接收 B/op | 网络发送 B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Main | 原版 | 3827.129 | 3843.544 | 7080.003 | 164.5788 | 164.5788 | 0 | 0 | 0 | 0 |
| Main | 候选版 | 1820.911 | 1834.966 | 4272.002 | 165.625 | 165.625 | 0 | 0 | 0 | 0 |
| Secondary | 原版 | 3832.557 | 3863.367 | 8616.003 | 165.1465 | 165.1465 | 0 | 0 | 0 | 0 |
| Secondary | 候选版 | 1547.217 | 1553.146 | 4312.001 | 165.4609 | 165.4609 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 原版 | 4683.156 | 4751.126 | 12344 | 165.3802 | 165.3802 | 0 | 0 | 0 | 0 |
| Regression · `encodeMixedUnreservedAndReservedUtf8Value` | 候选版 | 4645.327 | 4665.376 | 12344 | 166.0566 | 166.0566 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 原版 | 3594.795 | 3618.544 | 6864.003 | 172.5612 | 172.5612 | 0 | 0 | 0 | 0 |
| Regression · `encodeSurrogateAndNonAsciiUtf8Value` | 候选版 | 4747.965 | 4757.951 | 6864.004 | 173.1374 | 173.1374 | 0 | 0 | 0 | 0 |

[全部检查的原始数值、逐 fork 结果、回传记录与源码摘要](checks.json) · [最终补丁](final.patch) · [正式终评](official.json)
