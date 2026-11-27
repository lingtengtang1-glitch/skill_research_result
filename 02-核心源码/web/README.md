# 02-核心源码 / web

**对外入口**：让前端能列出任务、触发运行、拿到报告。2 个类。

## 两个类

| 类 | 位置 | 职责 |
|---|---|---|
| `FlowCodeRun` | `flow/Run/code/` | 原有「运行」按钮的后端入口（`FLOW_RUN` 流程） |
| `TaskController` | `core-web/` | 新增的 REST 接口：任务列表 / 运行任务 |

## `FlowCodeRun` 做了什么

前端点「运行」时发的是：

```
POST /api/engine/flow
{ "flowId": ".../FLOW_RUN", "params": { "structure": "画布JSON" } }
```

`FlowCodeRun.flowCodeRun(structure)` 的处理：

1. 解析 `structure`，依次尝试 `taskName` → `task` → `name` → `title` → `id`，找出匹配已注册任务的名字
2. 从 `TaskRegistry` 取到对应任务
3. 执行 `task.run()` 拿到 `ChainReport`
4. 把报告 JSON 作为流程出参 `result` 返回

> 改动前：这个类只调用一个示例流程 `FLOW_ADD`（算加法），与编排无关。

## `TaskController` 的两个接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/engine/task/list` | 返回所有已注册任务的 `name` + `title` |
| POST | `/api/engine/task/run?name=xxx` | 执行指定任务，返回报告（含 `reportText` 与 `reportJson`） |

返回结构（简化）：

```json
{
  "result": true, "status": 200,
  "data": { "value": {
      "name": "court-form-filling",
      "verdict": "passed",
      "summary": "全部 4 个节点执行成功",
      "totalNodes": 4, "failedNodes": 0,
      "findings": [],
      "nodeTable": [...],
      "reportText": "========== 编排执行报告 ==========",
      "reportJson": "{...}"
  }}
}
```

## 前端如何配合

`rsi-skill-platform` 的 `src/xpages/Login/index.tsx`：

- 启动时 `GET /skillTesting-core/api/engine/task/list` 填充下拉框
- 点「运行」时把 `taskName` 塞进 `structure`，调用 `FLOW_RUN`，把返回的报告显示在弹窗里

## 两条入口的关系

```
前端「运行」按钮 ──► FLOW_RUN ──► FlowCodeRun ─┐
                                              ├──► TaskRegistry ──► TaskOrchestration.run()
外部脚本/curl ────► /api/engine/task/run ─────┘
```

两条路径最终走同一个任务实现，产出同一份报告。
