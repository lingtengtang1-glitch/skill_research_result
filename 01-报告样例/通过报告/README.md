# 01-报告样例 / 通过报告

本目录存放**编排正确、没有发现问题时**生成的报告，用于展示"干净"状态的输出形态。

## 两个样例

| 文件 | 说明 | 节点数 |
|---|---|---|
| `v3.report.txt` / `.json` | 三次迭代后的最终版本（填表任务 4 步全部成功） | 4 |
| `court-form-filling.report.txt` / `.json` | 独立的 `court-form-filling` 任务（不含 v1/v2 迭代） | 4 |

## 通过时的报告长什么样

```
========== 编排执行报告 ==========
任务: court-form-filling-iteration
编排: v3
结论: 通过（4 个节点，失败 0 个）
摘要: 全部 4 个节点执行成功

---------- 节点执行 ----------
  n1-检查可填    pdf      ok   565ms  This PDF has fillable form fields
  n2-导出字段    pdf      ok   638ms  ...v3-fields.json
  n3-映射案件信息 mapping  ok     0ms  已填 12 个字段
  n4-生成PDF     pdf      ok   823ms  ...v3-filled.pdf

---------- 问题清单 ----------
  未发现编排问题。
```

## 判定的严格性

`verdict = "passed"` 的条件是：**没有任何 error 级问题**。

warn 级问题（例如 `EMPTY_OUTPUT`：技能成功但输出为空）**不会**让编排判为失败，
但会出现在问题清单里提醒注意。

## 对应产物

v3 这一版真实产出了填好的表格，见 `04-数据与产物\sc100-filled.pdf`（426 KB，11 个字段已填）。

## 相关文档

- 从失败到通过的完整过程 → `05-文档\v1-v3演进对照.md`
