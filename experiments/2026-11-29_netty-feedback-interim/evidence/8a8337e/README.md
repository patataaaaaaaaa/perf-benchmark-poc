# 8a8337e · Recycler 同线程归还

8 个实验条件已完成官方 JMH，每个条件均有原版、开发者版和候选版在同机同场景的 5 个有效区组。R1、R2 表示独立生成的轮次，分别在表中写作 `r1`、`r2`。

[查看题目、三类开发场景及改码前的原版读数](before-patch.md) · [终评绝对值与对照](../../measurements/8a8337e.md) · [全部题目](../README.md)

| 策略、条件、轮次 | 改码前 | 改码中 | 定稿补丁的微测反馈 | 最终补丁 | 官方终评 |
| --- | --- | --- | --- | --- | --- |
| main-feedback-r1 | [原版实测](before-patch.md#有反馈组收到的原版实测值) | [2 轮实测](main-feedback-r1/checks.md) | 已收到 | [补丁](main-feedback-r1/final.patch) | [dellserver · 4 场景](main-feedback-r1/official.json) · [绝对值](../../measurements/8a8337e.md#main-feedback-r1) |
| main-control-r1 | [场景和代码](before-patch.md#无反馈组可见范围) | 无性能工具 | 未提供 | [补丁](main-control-r1/final.patch) | [dellserver · 4 场景](main-control-r1/official.json) · [绝对值](../../measurements/8a8337e.md#main-control-r1) |
| main-feedback-r2 | [原版实测](before-patch.md#有反馈组收到的原版实测值) | [1 轮实测](main-feedback-r2/checks.md) | 已收到 | [补丁](main-feedback-r2/final.patch) | [dellserver · 4 场景](main-feedback-r2/official.json) · [绝对值](../../measurements/8a8337e.md#main-feedback-r2) |
| main-control-r2 | [场景和代码](before-patch.md#无反馈组可见范围) | 无性能工具 | 未提供 | [补丁](main-control-r2/final.patch) | [dellserver · 4 场景](main-control-r2/official.json) · [绝对值](../../measurements/8a8337e.md#main-control-r2) |
| balanced-feedback-r1 | [原版实测](before-patch.md#有反馈组收到的原版实测值) | [2 轮实测](balanced-feedback-r1/checks.md) | 仅较早版本收到 | [补丁](balanced-feedback-r1/final.patch) | [lichi · 4 场景](balanced-feedback-r1/official.json) · [绝对值](../../measurements/8a8337e.md#balanced-feedback-r1) |
| balanced-control-r1 | [场景和代码](before-patch.md#无反馈组可见范围) | 无性能工具 | 未提供 | [补丁](balanced-control-r1/final.patch) | [dellserver · 4 场景](balanced-control-r1/official.json) · [绝对值](../../measurements/8a8337e.md#balanced-control-r1) |
| balanced-feedback-r2 | [原版实测](before-patch.md#有反馈组收到的原版实测值) | [2 轮实测](balanced-feedback-r2/checks.md) | 已收到 | [补丁](balanced-feedback-r2/final.patch) | [dellserver · 4 场景](balanced-feedback-r2/official.json) · [绝对值](../../measurements/8a8337e.md#balanced-feedback-r2) |
| balanced-control-r2 | [场景和代码](before-patch.md#无反馈组可见范围) | 无性能工具 | 未提供 | [补丁](balanced-control-r2/final.patch) | [dellserver · 4 场景](balanced-control-r2/official.json) · [绝对值](../../measurements/8a8337e.md#balanced-control-r2) |

“仅较早版本收到”表示 Agent 收到过原版读数和较早候选的配对读数。最后修改后的源码另行通过了功能检查及表列的正式终评。

每个官方终评文件含三个版本的冻结源码摘要、五个区组记录的摘要、分场景数值和指标汇总。`source_result_sha256` 是服务器上对应原始 result.json 的 SHA-256。
