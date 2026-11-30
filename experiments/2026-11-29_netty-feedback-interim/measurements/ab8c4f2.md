# ab8c4f2 · 正式 JMH 测量

同场景的原版、开发者版和候选版在同一主机配对。绝对值为 5 个有效区组的算术平均。RSS 和高水位换算为 MiB，存储读写为 B/op。带参数的场景分别计数。

[返回阶段汇报](../README.md)

## balanced-feedback-r1

有反馈，末版收到反馈 · dellserver · 5 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +41.28% | +29.20% | +29.21% | -0.49% | -0.53% |
| 开发者版 | -15.28% | -18.02% | -17.96% | -0.18% | -0.20% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| lookupNameAndValueMatchFirst | 原版 | ns/op | 15.4575 | 15.5326 | 1.03854e-05 | 108.202 | 109.207 | 0 | 0 |
| lookupNameAndValueMatchFirst | 开发者版 | ns/op | 13.3892 | 13.4562 | 9.01931e-06 | 108.648 | 109.678 | 0 | 0 |
| lookupNameAndValueMatchFirst | 候选版 | ns/op | 15.4514 | 15.5309 | 1.04104e-05 | 108.537 | 109.519 | 0 | 0 |
| lookupNameAndValueMatchLast | 原版 | ns/op | 60.5868 | 60.8544 | 4.07927e-05 | 108.317 | 109.281 | 0 | 0 |
| lookupNameAndValueMatchLast | 开发者版 | ns/op | 66.0744 | 66.4275 | 4.45294e-05 | 109.619 | 110.488 | 0 | 0 |
| lookupNameAndValueMatchLast | 候选版 | ns/op | 60.5774 | 60.8749 | 4.07185e-05 | 109.81 | 110.628 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 原版 | ns/op | 91.1021 | 91.5427 | 6.13984e-05 | 109.502 | 110.269 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 开发者版 | ns/op | 13.1876 | 13.2658 | 8.89461e-06 | 107.985 | 108.915 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 候选版 | ns/op | 18.5729 | 18.6713 | 1.2501e-05 | 110.613 | 111.532 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 原版 | ns/op | 19.1464 | 19.2523 | 1.29137e-05 | 108.189 | 109.213 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 开发者版 | ns/op | 10.8743 | 10.9334 | 7.32929e-06 | 109.652 | 110.357 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 候选版 | ns/op | 16.7037 | 16.7898 | 1.12576e-05 | 108.316 | 109.459 | 0 | 0 |
| lookupNoNameMatch | 原版 | ns/op | 4.11826 | 4.13844 | 2.76886e-06 | 108.891 | 109.6 | 0 | 0 |
| lookupNoNameMatch | 开发者版 | ns/op | 4.11576 | 4.1364 | 2.76657e-06 | 108.887 | 109.887 | 0 | 0 |
| lookupNoNameMatch | 候选版 | ns/op | 4.11811 | 4.14086 | 2.77223e-06 | 108.47 | 109.315 | 0 | 0 |

## balanced-feedback-r2

有反馈，末版收到反馈 · dellserver · 5 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +48.31% | +32.58% | +32.54% | -0.34% | -0.29% |
| 开发者版 | -15.89% | -18.86% | -18.89% | -0.33% | -0.40% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| lookupNameAndValueMatchFirst | 原版 | ns/op | 15.6028 | 15.6837 | 1.05185e-05 | 109.186 | 110.263 | 0 | 0 |
| lookupNameAndValueMatchFirst | 开发者版 | ns/op | 14.0147 | 14.0825 | 9.4537e-06 | 109.391 | 110.223 | 0 | 0 |
| lookupNameAndValueMatchFirst | 候选版 | ns/op | 16.4934 | 16.5699 | 1.1112e-05 | 109.51 | 110.371 | 0 | 0 |
| lookupNameAndValueMatchLast | 原版 | ns/op | 60.617 | 60.89 | 4.0768e-05 | 108.785 | 109.748 | 0 | 0 |
| lookupNameAndValueMatchLast | 开发者版 | ns/op | 66.1623 | 66.5209 | 4.45254e-05 | 109.094 | 109.731 | 0 | 0 |
| lookupNameAndValueMatchLast | 候选版 | ns/op | 65.7749 | 66.1114 | 4.43415e-05 | 109.492 | 110.515 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 原版 | ns/op | 125.567 | 126.233 | 8.46338e-05 | 109.599 | 110.578 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 开发者版 | ns/op | 12.6699 | 12.7412 | 8.53462e-06 | 108.006 | 108.849 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 候选版 | ns/op | 16.6277 | 16.711 | 1.12093e-05 | 109.544 | 110.416 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 原版 | ns/op | 18.9979 | 19.0998 | 1.28022e-05 | 108.736 | 109.54 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 开发者版 | ns/op | 10.8462 | 10.9039 | 7.31379e-06 | 108.923 | 109.828 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 候选版 | ns/op | 16.6372 | 16.7261 | 1.12155e-05 | 109.163 | 109.935 | 0 | 0 |
| lookupNoNameMatch | 原版 | ns/op | 4.118 | 4.14123 | 2.76752e-06 | 108.382 | 109.347 | 0 | 0 |
| lookupNoNameMatch | 开发者版 | ns/op | 4.12111 | 4.14297 | 2.77065e-06 | 109.34 | 110.237 | 0 | 0 |
| lookupNoNameMatch | 候选版 | ns/op | 4.12023 | 4.14111 | 2.76994e-06 | 108.815 | 109.81 | 0 | 0 |

## main-feedback-r2

有反馈，末版收到反馈 · dellserver · 5 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +45.80% | +31.40% | +31.41% | -0.37% | -0.46% |
| 开发者版 | -16.30% | -19.44% | -19.46% | -0.33% | -0.40% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| lookupNameAndValueMatchFirst | 原版 | ns/op | 15.4677 | 15.5331 | 1.04143e-05 | 108.394 | 109.352 | 0 | 0 |
| lookupNameAndValueMatchFirst | 开发者版 | ns/op | 13.5322 | 13.6037 | 9.11166e-06 | 108.769 | 109.599 | 0 | 0 |
| lookupNameAndValueMatchFirst | 候选版 | ns/op | 15.4683 | 15.5446 | 1.04215e-05 | 109.059 | 109.956 | 0 | 0 |
| lookupNameAndValueMatchLast | 原版 | ns/op | 60.6052 | 60.9043 | 4.08137e-05 | 108.645 | 109.391 | 0 | 0 |
| lookupNameAndValueMatchLast | 开发者版 | ns/op | 66.0669 | 66.3883 | 4.45088e-05 | 108.566 | 109.479 | 0 | 0 |
| lookupNameAndValueMatchLast | 候选版 | ns/op | 63.1737 | 63.498 | 4.25967e-05 | 109.011 | 110.073 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 原版 | ns/op | 103.252 | 103.779 | 6.96445e-05 | 108.915 | 109.708 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 开发者版 | ns/op | 12.671 | 12.7372 | 8.54204e-06 | 108.484 | 109.287 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 候选版 | ns/op | 16.7366 | 16.8207 | 1.12835e-05 | 108.852 | 109.547 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 原版 | ns/op | 19.0547 | 19.1477 | 1.28435e-05 | 107.873 | 108.833 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 开发者版 | ns/op | 9.85186 | 9.90508 | 6.64578e-06 | 109.011 | 109.879 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 候选版 | ns/op | 16.6594 | 16.7396 | 1.12319e-05 | 108.851 | 110.021 | 0 | 0 |
| lookupNoNameMatch | 原版 | ns/op | 4.12339 | 4.1443 | 2.77388e-06 | 109.54 | 110.215 | 0 | 0 |
| lookupNoNameMatch | 开发者版 | ns/op | 4.11967 | 4.14307 | 2.77112e-06 | 108.745 | 109.546 | 0 | 0 |
| lookupNoNameMatch | 候选版 | ns/op | 4.12011 | 4.14167 | 2.76821e-06 | 109.615 | 110.395 | 0 | 0 |

## main-feedback-r1

有反馈，末版收到反馈 · dellserver · 5 个场景 · 每场景 5 个有效区组。

| 同批参照 | 提速 | CPU 时间减少 | 堆分配减少 | RSS 减少 | 高水位减少 |
| --- | --- | --- | --- | --- | --- |
| 原版 | +41.54% | +29.36% | +29.41% | +0.01% | -0.06% |
| 开发者版 | -18.22% | -22.27% | -22.21% | -0.22% | -0.19% |

| 场景与参数 | 版本 | 主指标单位 | 主指标 | CPU（ns/op） | 堆分配（B/op） | RSS（MiB） | 高水位（MiB） | 存储读（B/op） | 存储写（B/op） |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| lookupNameAndValueMatchFirst | 原版 | ns/op | 15.4649 | 15.5375 | 1.04171e-05 | 109.288 | 110.093 | 0 | 0 |
| lookupNameAndValueMatchFirst | 开发者版 | ns/op | 13.5563 | 13.6167 | 9.12556e-06 | 108.724 | 109.686 | 0 | 0 |
| lookupNameAndValueMatchFirst | 候选版 | ns/op | 19.4402 | 19.5287 | 1.30805e-05 | 109.07 | 110.01 | 0 | 0 |
| lookupNameAndValueMatchLast | 原版 | ns/op | 60.5551 | 60.8839 | 4.0757e-05 | 109.919 | 110.614 | 0 | 0 |
| lookupNameAndValueMatchLast | 开发者版 | ns/op | 66.0786 | 66.4027 | 4.44956e-05 | 108.801 | 109.627 | 0 | 0 |
| lookupNameAndValueMatchLast | 候选版 | ns/op | 45.0395 | 45.2536 | 3.03047e-05 | 109.62 | 110.353 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 原版 | ns/op | 102.047 | 102.627 | 6.8749e-05 | 109.584 | 110.379 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 开发者版 | ns/op | 12.6744 | 12.7457 | 8.54497e-06 | 109.292 | 110.034 | 0 | 0 |
| lookupNameOnlyMatchBeginTable | 候选版 | ns/op | 18.7536 | 18.8558 | 1.26263e-05 | 109.349 | 109.912 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 原版 | ns/op | 18.8065 | 18.9046 | 1.26743e-05 | 108.672 | 109.606 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 开发者版 | ns/op | 9.84029 | 9.89497 | 6.63595e-06 | 109.554 | 110.396 | 0 | 0 |
| lookupNameOnlyMatchEndTable | 候选版 | ns/op | 18.7312 | 18.827 | 1.25946e-05 | 108.025 | 109.12 | 0 | 0 |
| lookupNoNameMatch | 原版 | ns/op | 4.11688 | 4.14009 | 2.7701e-06 | 109.058 | 109.626 | 0 | 0 |
| lookupNoNameMatch | 开发者版 | ns/op | 4.1467 | 4.17178 | 2.78321e-06 | 108.872 | 109.881 | 0 | 0 |
| lookupNoNameMatch | 候选版 | ns/op | 4.11789 | 4.14232 | 2.77067e-06 | 110.407 | 111.264 | 0 | 0 |
