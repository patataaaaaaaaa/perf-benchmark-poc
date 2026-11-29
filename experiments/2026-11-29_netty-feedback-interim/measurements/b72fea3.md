# b72fea3 · 正式 JMH 测量

同场景的原版、开发者版和候选版在同一主机配对。绝对值为 5 个有效区组的算术平均。RSS 和高水位换算为 MiB，存储读写为 B/op。带参数的场景分别计数。

[返回阶段汇报](../README.md)

## balanced-control-r1

无反馈 · dellserver · 2 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +24.47% | +19.65% | +0.00% | +0.63% | +0.40% |
| 开发者版 | +1.64% | +1.58% | +0.00% | +0.72% | +0.62% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 原版 | ops/s | 4.55879e+06 | 220.591 | 24.0001 | 221.662 | 223.379 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 开发者版 | ops/s | 5.81322e+06 | 172.953 | 24.0001 | 222.134 | 224.647 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 候选版 | ops/s | 5.96013e+06 | 168.825 | 24.0001 | 220.725 | 223.008 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 原版 | ops/s | 4.99702e+06 | 201.281 | 24.0001 | 222.855 | 224.492 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 开发者版 | ops/s | 5.87723e+06 | 171.11 | 24.0001 | 222.781 | 224.243 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 候选版 | ops/s | 5.92156e+06 | 169.782 | 24.0001 | 220.999 | 223.088 | 0 | 0 |

## balanced-control-r2

无反馈 · dellserver · 2 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +22.06% | +18.09% | +0.00% | +0.75% | +0.35% |
| 开发者版 | +0.26% | +0.29% | +0.00% | +0.56% | +0.34% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 原版 | ops/s | 4.72862e+06 | 213.578 | 24.0001 | 222.248 | 223.684 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 开发者版 | ops/s | 5.90061e+06 | 170.485 | 24.0001 | 222.363 | 223.879 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 候选版 | ops/s | 5.9234e+06 | 169.746 | 24.0001 | 221.394 | 223.657 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 原版 | ops/s | 5.0321e+06 | 199.935 | 24.0001 | 223.178 | 224.682 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 开发者版 | ops/s | 5.96421e+06 | 168.644 | 24.0001 | 222.232 | 224.458 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 候选版 | ops/s | 5.97188e+06 | 168.407 | 24.0001 | 220.697 | 223.161 | 0 | 0 |

## balanced-feedback-r1

有反馈，末版收到反馈 · dellserver · 2 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +22.59% | +18.44% | +0.00% | +0.73% | +0.46% |
| 开发者版 | +0.13% | +0.11% | +0.00% | +0.33% | +0.27% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 原版 | ops/s | 4.56994e+06 | 220.004 | 24.0001 | 222.574 | 224.04 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 开发者版 | ops/s | 5.87137e+06 | 171.33 | 24.0001 | 221.593 | 223.514 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 候选版 | ops/s | 5.82672e+06 | 172.668 | 24.0001 | 220.634 | 222.886 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 原版 | ops/s | 5.02706e+06 | 200.133 | 24.0001 | 222.127 | 224.166 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 开发者版 | ops/s | 5.86554e+06 | 171.343 | 24.0001 | 221.338 | 223.809 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 候选版 | ops/s | 5.92553e+06 | 169.62 | 24.0001 | 220.833 | 223.249 | 0 | 0 |

## balanced-feedback-r2

有反馈，末版收到反馈 · dellserver · 2 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +24.84% | +19.86% | +0.00% | +0.52% | +0.32% |
| 开发者版 | +2.49% | +2.33% | +0.00% | +0.28% | +0.19% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 原版 | ops/s | 4.56712e+06 | 220.32 | 24.0001 | 221.982 | 223.457 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 开发者版 | ops/s | 5.80066e+06 | 173.375 | 24.0001 | 222.012 | 223.875 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 候选版 | ops/s | 5.94717e+06 | 169.209 | 24.0001 | 221.761 | 223.756 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 原版 | ops/s | 5.03148e+06 | 199.848 | 24.0001 | 223.025 | 224.993 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 开发者版 | ops/s | 5.87942e+06 | 170.993 | 24.0001 | 221.95 | 223.954 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 候选版 | ops/s | 6.02192e+06 | 167.108 | 24.0001 | 220.952 | 223.243 | 0 | 0 |

## main-control-r1

无反馈 · dellserver · 2 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +21.53% | +17.66% | +0.00% | +0.88% | +0.65% |
| 开发者版 | -0.98% | -1.08% | -0.00% | +0.40% | +0.37% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 原版 | ops/s | 4.66202e+06 | 216.096 | 24.0001 | 222.66 | 224.241 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 开发者版 | ops/s | 5.89971e+06 | 170.37 | 24.0001 | 221.853 | 223.844 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 候选版 | ops/s | 5.87694e+06 | 171.255 | 24.0001 | 220.497 | 222.766 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 原版 | ops/s | 5.00197e+06 | 201.018 | 24.0001 | 222.785 | 224.664 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 开发者版 | ops/s | 5.9484e+06 | 169.032 | 24.0001 | 221.435 | 223.77 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 候选版 | ops/s | 5.85686e+06 | 171.867 | 24.0001 | 221.043 | 223.21 | 0 | 0 |

## main-control-r2

无反馈 · dellserver · 2 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | -7.99% | -8.66% | -0.00% | +0.68% | +0.92% |
| 开发者版 | -25.49% | -34.26% | -0.00% | +0.47% | +0.85% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 原版 | ops/s | 4.56896e+06 | 220.239 | 24.0001 | 222.471 | 224.174 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 开发者版 | ops/s | 5.79905e+06 | 173.364 | 24.0001 | 221.827 | 224.032 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 候选版 | ops/s | 4.38618e+06 | 229.339 | 24.0002 | 220.99 | 222.432 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 原版 | ops/s | 4.99826e+06 | 201.22 | 24.0001 | 222.268 | 224.447 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 开发者版 | ops/s | 6.00683e+06 | 167.474 | 24.0001 | 221.979 | 224.268 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 候选版 | ops/s | 4.4078e+06 | 228.167 | 24.0002 | 220.714 | 222.071 | 0 | 0 |

## main-feedback-r1

有反馈，末版收到反馈 · dellserver · 2 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +65.41% | +39.49% | +0.00% | +0.56% | +0.04% |
| 开发者版 | +34.44% | +25.56% | +0.00% | +0.24% | +0.13% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 原版 | ops/s | 4.56934e+06 | 220.107 | 24.0001 | 222.497 | 223.75 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 开发者版 | ops/s | 5.91119e+06 | 170.257 | 24.0001 | 221.857 | 224.156 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 候选版 | ops/s | 7.96309e+06 | 126.515 | 24.0001 | 221.813 | 224.434 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 原版 | ops/s | 5.05198e+06 | 198.971 | 24.0001 | 222.957 | 224.844 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 开发者版 | ops/s | 5.91218e+06 | 170.024 | 24.0001 | 222.181 | 224.847 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 候选版 | ops/s | 7.93682e+06 | 126.845 | 24.0001 | 221.152 | 223.977 | 0 | 0 |

## main-feedback-r2

有反馈，末版收到反馈 · dellserver · 2 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +20.98% | +17.33% | +0.00% | +0.67% | +0.57% |
| 开发者版 | -2.20% | -2.27% | -0.00% | +0.66% | +0.59% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 原版 | ops/s | 4.57457e+06 | 219.87 | 24.0001 | 222.595 | 224.375 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 开发者版 | ops/s | 5.87343e+06 | 171.218 | 24.0001 | 222.444 | 224.202 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Dec 2016 19:18:46 GMT | 候选版 | ops/s | 5.71286e+06 | 176.46 | 24.0001 | 221.075 | 223.052 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 原版 | ops/s | 5.02646e+06 | 200.071 | 24.0001 | 222.78 | 224.711 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 开发者版 | ops/s | 5.9911e+06 | 167.875 | 24.0001 | 222.852 | 224.973 | 0 | 0 |
| parseHttpHeaderDateFormatterNew DATE_STRING=Sun, 27 Jan 2016 19:18:46 GMT | 候选版 | ops/s | 5.89631e+06 | 170.517 | 24.0001 | 221.295 | 223.493 | 0 | 0 |
