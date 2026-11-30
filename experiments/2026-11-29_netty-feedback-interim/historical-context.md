# 历史 OpenCode、GPT Chat 与 GPT + Codex 速度对照

所有版本均相对各自批次原版。OpenCode 和 GPT Chat 补充列保留上一版汇报的比较口径，8K 无有效候选的题选用 32K 无 RAG 补测。十道本批有结果的题中，有反馈补丁平均速度在 7 道上高于历史 OpenCode。

[返回实验汇报](README.md) · [历史六组基线及区组数据](../2026-11-23_netty-baseline-report/README.md)

| 题目 | 本批已测有反馈组 | 本批有反馈平均提速 | 历史 OpenCode 无 RAG | 历史 GPT Chat | 历史 GPT + Codex |
| --- | --- | --- | --- | --- | --- |
| 定时任务编号 `2791f0f` | 0 | — | +106.61%（8K） | +126.69% | +62.98% |
| [HPACK 静态表查找 `2ed95c9`](evidence/2ed95c9/README.md) | 3 | +18.68% | -48.56%（32K） | -6.06% | +17.61% |
| [Recycler 队首取对象 `5a9b28a`](evidence/5a9b28a/README.md) | 4 | -9.09% | -15.31%（8K） | -14.37% | -17.56% |
| [字节数组比较 `67d3a78`](evidence/67d3a78/README.md) | 4 | +16.83% | +5.68%（8K） | +5.39% | +6.34% |
| [查询字符串编码 `687308b`](evidence/687308b/README.md) | 4 | +18.57% | +15.19%（8K） | +41.32% | +48.09% |
| [ByteBuf 转字符串 `87ec2f8`](evidence/87ec2f8/README.md) | 4 | +46.65% | +38.33%（8K） | +42.21% | +50.36% |
| [Recycler 同线程归还 `8a8337e`](evidence/8a8337e/README.md) | 4 | +2.04% | +4.70%（32K） | +6.03% | -6.42% |
| [查询字符串解码 `95b8db0`](evidence/95b8db0/README.md) | 4 | +1.72% | +3.29%（8K） | +8.76% | -0.62% |
| epoll 事件循环唤醒 `9abeaf1` | 0 | — | +23.66%（32K） | +24.08% | +23.67% |
| [HPACK 静态表扫描 `ab8c4f2`](evidence/ab8c4f2/README.md) | 4 | +44.20% | +59.04%（8K） | +58.45% | +46.83% |
| [HTTP 日期解析 `b72fea3`](evidence/b72fea3/README.md) | 4 | +32.29% | +29.01%（8K） | -5.21% | -5.31% |
| [跨线程定时任务提交 `feb804d`](evidence/feb804d/README.md) | 4 | +4.72% | +1.63%（32K） | +3.07% | +1.70% |
