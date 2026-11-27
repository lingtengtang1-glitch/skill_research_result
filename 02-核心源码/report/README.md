# 02-核心源码 / report

**报告生成方案的主体**：8 个类，实现"执行事实 → 诊断结论 → 交付文件"的完整链路。

## 类清单

| 类 | 职责 | 关键点 |
|---|---|---|
| `NodeRun` | 单个节点的执行记录 | 成功/失败、异常类型、消息、堆栈、输出、耗时 |
| `ChainRun` | 整条链（节点 + 连线） | 提供 `upstreamOf()` 用于判断上游失败 |
| `Finding` | 一条问题发现 | 分类 + 证据 + 修复建议 + 关联节点 |
| `FindingCategory` | 问题分类常量 | 7 类：`SKILL_NOT_FOUND` / `INPUT_MISSING` / `CONFIG_ERROR` / `PARAM_MISSING` / `UPSTREAM_FAILED` / `SKILL_ERROR` / `EMPTY_OUTPUT` / `ORPHAN_NODE` |
| `ChainReport` | 报告对象 | verdict / summary / findings / nodeTable |
| `ReportGenerator` | **规则引擎**（核心） | 按顺序做关键词匹配，算 verdict 与摘要 |
| `ReportRenderer` | 渲染器 | `toText()` 纯 StringBuilder；`toJson()` fastjson |
| `ChainRecorder` | 执行记录器 | 包装每次技能调用，捕获异常，自动加边，出报告 |

## 生成流程

```
ChainRecorder.step(...)          ← 你编排时每步调用一次
   ├ 计时
   ├ try { action.run() }        ← 成功
   └ catch (Throwable t) { ... } ← 失败：记录类型+消息+堆栈
   └ 自动加边：上一步 → 这一步
        ↓
    ChainRun（全部执行事实）
        ↓
ReportGenerator.generate(run)
   ├ 逐节点：失败？→ classifyFailure()；成功但空输出？→ EMPTY_OUTPUT
   ├ 逐节点：上游失败？→ UPSTREAM_FAILED（带 related）
   └ 算 verdict（有 error 即 failed）+ summary（取第一条 error 当根因）
        ↓
    ChainReport
        ↓
ReportRenderer.toText / toJson → .report.txt / .report.json
```

## 分类规则的判定顺序（重要）

```
1. SKILL_NOT_FOUND   流程未找到 / FlowNotFoundException
2. INPUT_MISSING     No such file / FileNotFound / 文件不存在
3. CONFIG_ERROR      找不到 skill-data 目录 / 技能脚本不存在
4. PARAM_MISSING     NullPointerException / 结果不存在 / 缺少参数 / 需要入参
5. SKILL_ERROR       以上都不匹配
```

顺序不可随意调整：`INPUT_MISSING` 必须排在 `CONFIG_ERROR` 前面，
否则 Python traceback 里含有的 `skill-data` 路径字样会让"文件不存在"被误判成"环境没配好"。

## 为什么全部是确定性代码

八个类的 import 只有 `java.io.*`、`java.util.*`、`com.alibaba.fastjson.JSON`。
没有 HTTP、没有模型调用、没有随机数。同一执行记录必得同一报告（详见 `06-实验证据\确定性验证.md`）。

## 原理详解

见 `05-文档\报告生成原理.md`。
