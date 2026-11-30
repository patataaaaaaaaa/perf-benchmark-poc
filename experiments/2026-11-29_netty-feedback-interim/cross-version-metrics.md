# 两种策略与原版、开发者版、历史 Codex 版的速度和资源对照

每行比较一个正式 JMH 指标。原版为 0%，正数表示提速或资源用量减少。本批的两个策略分别列出。开发者列汇总本题已完成有反馈条件中测得的开发者版，每个条件等权。最后一列用每个候选与同批开发者的逐区组读数直接比较。历史 GPT + Codex 相对其历史批次原版归一。不同机器和日期之间的数字仅作描述性比较。正式测试中存储 I/O 大多为零，详见每题链接的绝对值（B/op）。CPU 为每次操作的 CPU 时间，堆分配为每次操作分配的字节数，RSS 和高水位为进程级采样。HPACK 静态表查找的堆分配接近零，应同时查看 B/op 原值。

[返回实验汇报](README.md) · [本批逐条件比较](conditions.md) · [历史 Codex 分场景绝对测量](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md)

| 题目 | 指标 | 原版 | 同批开发者 | 历史 GPT + Codex | 本批 Main | 本批 Balanced | 本批合计较同批开发者 |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [HPACK 静态表查找 `2ed95c9`](measurements/2ed95c9.md) | 速度 | 0% | +184.68% | [+17.61%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#2ed95c9) | +29.69% | -0.61% | -58.31% |
| [HPACK 静态表查找 `2ed95c9`](measurements/2ed95c9.md) | CPU 时间 | 0% | +64.87% | [+15.00%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#2ed95c9) | +22.90% | -0.60% | -139.86% |
| [HPACK 静态表查找 `2ed95c9`](measurements/2ed95c9.md) | 堆分配 | 0% | +64.86% | [+15.02%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#2ed95c9) | +22.88% | -0.64% | -139.85% |
| [HPACK 静态表查找 `2ed95c9`](measurements/2ed95c9.md) | RSS | 0% | +1.11% | [+0.90%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#2ed95c9) | +1.22% | +0.54% | -0.12% |
| [HPACK 静态表查找 `2ed95c9`](measurements/2ed95c9.md) | 内存高水位 | 0% | +1.17% | [+0.97%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#2ed95c9) | +1.25% | +0.65% | -0.12% |
| [Recycler 队首取对象 `5a9b28a`](measurements/5a9b28a.md) | 速度 | 0% | -2.33% | [-17.56%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#5a9b28a) | -6.86% | -11.26% | -6.92% |
| [Recycler 队首取对象 `5a9b28a`](measurements/5a9b28a.md) | CPU 时间 | 0% | -2.38% | [-21.29%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#5a9b28a) | -7.35% | -12.68% | -7.43% |
| [Recycler 队首取对象 `5a9b28a`](measurements/5a9b28a.md) | 堆分配 | 0% | -3.12% | [-13.61%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#5a9b28a) | -22.02% | -5.88% | -10.23% |
| [Recycler 队首取对象 `5a9b28a`](measurements/5a9b28a.md) | RSS | 0% | -0.01% | [+0.14%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#5a9b28a) | -0.73% | +1.25% | +0.27% |
| [Recycler 队首取对象 `5a9b28a`](measurements/5a9b28a.md) | 内存高水位 | 0% | -0.02% | [+0.21%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#5a9b28a) | -0.66% | +1.17% | +0.27% |
| [字节数组比较 `67d3a78`](measurements/67d3a78.md) | 速度 | 0% | +11.62% | [+6.34%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#67d3a78) | +17.42% | +16.26% | +4.67% |
| [字节数组比较 `67d3a78`](measurements/67d3a78.md) | CPU 时间 | 0% | +10.41% | [+5.97%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#67d3a78) | +14.83% | +14.00% | +4.47% |
| [字节数组比较 `67d3a78`](measurements/67d3a78.md) | 堆分配 | 0% | +10.35% | [+5.95%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#67d3a78) | +14.86% | +13.91% | +4.51% |
| [字节数组比较 `67d3a78`](measurements/67d3a78.md) | RSS | 0% | +0.02% | [-0.13%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#67d3a78) | +0.19% | +0.09% | +0.12% |
| [字节数组比较 `67d3a78`](measurements/67d3a78.md) | 内存高水位 | 0% | +0.03% | [-0.10%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#67d3a78) | +0.18% | +0.10% | +0.11% |
| [查询字符串编码 `687308b`](measurements/687308b.md) | 速度 | 0% | +34.52% | [+48.09%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#687308b) | +14.30% | +23.01% | -11.86% |
| [查询字符串编码 `687308b`](measurements/687308b.md) | CPU 时间 | 0% | +25.59% | [+32.35%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#687308b) | +12.48% | +18.65% | -13.41% |
| [查询字符串编码 `687308b`](measurements/687308b.md) | 堆分配 | 0% | +9.55% | [+10.06%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#687308b) | +9.33% | +7.18% | -1.42% |
| [查询字符串编码 `687308b`](measurements/687308b.md) | RSS | 0% | -0.30% | [-0.18%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#687308b) | +0.08% | -0.30% | +0.19% |
| [查询字符串编码 `687308b`](measurements/687308b.md) | 内存高水位 | 0% | -0.20% | [-0.09%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#687308b) | -0.01% | -0.18% | +0.11% |
| [ByteBuf 转字符串 `87ec2f8`](measurements/87ec2f8.md) | 速度 | 0% | +87.40% | [+50.36%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#87ec2f8) | +37.29% | +56.65% | -21.74% |
| [ByteBuf 转字符串 `87ec2f8`](measurements/87ec2f8.md) | CPU 时间 | 0% | +46.32% | [+33.02%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#87ec2f8) | +26.71% | +35.63% | -27.95% |
| [ByteBuf 转字符串 `87ec2f8`](measurements/87ec2f8.md) | 堆分配 | 0% | +21.90% | [+9.26%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#87ec2f8) | +4.58% | +21.28% | -10.96% |
| [ByteBuf 转字符串 `87ec2f8`](measurements/87ec2f8.md) | RSS | 0% | -2.90% | [-2.75%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#87ec2f8) | -2.68% | -2.29% | +0.41% |
| [ByteBuf 转字符串 `87ec2f8`](measurements/87ec2f8.md) | 内存高水位 | 0% | -2.90% | [-2.74%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#87ec2f8) | -2.67% | -2.29% | +0.41% |
| [Recycler 同线程归还 `8a8337e`](measurements/8a8337e.md) | 速度 | 0% | -6.06% | [-6.42%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#8a8337e) | +2.90% | +1.18% | +8.62% |
| [Recycler 同线程归还 `8a8337e`](measurements/8a8337e.md) | CPU 时间 | 0% | -6.39% | [-6.88%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#8a8337e) | +2.82% | +1.27% | +7.93% |
| [Recycler 同线程归还 `8a8337e`](measurements/8a8337e.md) | 堆分配 | 0% | -2.93% | [-6.25%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#8a8337e) | +4.55% | +3.76% | +6.89% |
| [Recycler 同线程归还 `8a8337e`](measurements/8a8337e.md) | RSS | 0% | -0.04% | [0.00%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#8a8337e) | +0.01% | -0.24% | -0.07% |
| [Recycler 同线程归还 `8a8337e`](measurements/8a8337e.md) | 内存高水位 | 0% | +0.03% | [+0.09%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#8a8337e) | +0.01% | -0.18% | -0.12% |
| [查询字符串解码 `95b8db0`](measurements/95b8db0.md) | 速度 | 0% | -2.37% | [-0.62%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#95b8db0) | 0.00% | +3.47% | +4.19% |
| [查询字符串解码 `95b8db0`](measurements/95b8db0.md) | CPU 时间 | 0% | -2.41% | [-0.55%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#95b8db0) | -0.02% | +3.33% | +3.98% |
| [查询字符串解码 `95b8db0`](measurements/95b8db0.md) | 堆分配 | 0% | +5.73% | [+5.43%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#95b8db0) | +10.45% | +9.61% | +4.56% |
| [查询字符串解码 `95b8db0`](measurements/95b8db0.md) | RSS | 0% | -2.77% | [-2.27%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#95b8db0) | +0.08% | -1.41% | +2.05% |
| [查询字符串解码 `95b8db0`](measurements/95b8db0.md) | 内存高水位 | 0% | -4.51% | [-4.69%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#95b8db0) | +0.06% | -2.24% | +3.28% |
| [HPACK 静态表扫描 `ab8c4f2`](measurements/ab8c4f2.md) | 速度 | 0% | +72.55% | [+46.83%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#ab8c4f2) | +43.65% | +44.75% | -16.43% |
| [HPACK 静态表扫描 `ab8c4f2`](measurements/ab8c4f2.md) | CPU 时间 | 0% | +42.03% | [+31.90%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#ab8c4f2) | +30.39% | +30.91% | -19.64% |
| [HPACK 静态表扫描 `ab8c4f2`](measurements/ab8c4f2.md) | 堆分配 | 0% | +42.03% | [+31.87%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#ab8c4f2) | +30.42% | +30.90% | -19.62% |
| [HPACK 静态表扫描 `ab8c4f2`](measurements/ab8c4f2.md) | RSS | 0% | -0.03% | [-0.02%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#ab8c4f2) | -0.18% | -0.41% | -0.27% |
| [HPACK 静态表扫描 `ab8c4f2`](measurements/ab8c4f2.md) | 内存高水位 | 0% | -0.03% | [-0.04%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#ab8c4f2) | -0.26% | -0.41% | -0.30% |
| [HTTP 日期解析 `b72fea3`](measurements/b72fea3.md) | 速度 | 0% | +22.74% | [-5.31%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#b72fea3) | +41.46% | +23.71% | +7.78% |
| [HTTP 日期解析 `b72fea3`](measurements/b72fea3.md) | CPU 时间 | 0% | +18.55% | [-5.57%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#b72fea3) | +29.27% | +19.16% | +7.17% |
| [HTTP 日期解析 `b72fea3`](measurements/b72fea3.md) | 堆分配 | 0% | 0.00% | [0.00%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#b72fea3) | 0.00% | 0.00% | 0.00% |
| [HTTP 日期解析 `b72fea3`](measurements/b72fea3.md) | RSS | 0% | +0.24% | [+1.22%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#b72fea3) | +0.62% | +0.62% | +0.38% |
| [HTTP 日期解析 `b72fea3`](measurements/b72fea3.md) | 内存高水位 | 0% | +0.06% | [+1.04%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#b72fea3) | +0.30% | +0.39% | +0.29% |
| [跨线程定时任务提交 `feb804d`](measurements/feb804d.md) | 速度 | 0% | +3.92% | [+1.70%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#feb804d) | +4.53% | +4.91% | +0.77% |
| [跨线程定时任务提交 `feb804d`](measurements/feb804d.md) | CPU 时间 | 0% | -9.10% | [+1.41%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#feb804d) | +2.67% | +3.72% | +11.27% |
| [跨线程定时任务提交 `feb804d`](measurements/feb804d.md) | 堆分配 | 0% | +23.37% | [+15.66%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#feb804d) | +15.66% | +19.61% | -7.45% |
| [跨线程定时任务提交 `feb804d`](measurements/feb804d.md) | RSS | 0% | +0.05% | [-0.26%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#feb804d) | -0.01% | +0.05% | -0.04% |
| [跨线程定时任务提交 `feb804d`](measurements/feb804d.md) | 内存高水位 | 0% | +0.10% | [-0.35%](../2026-11-23_netty-baseline-report/absolute-measurements/gpt-codex.md#feb804d) | +0.01% | +0.07% | -0.06% |
