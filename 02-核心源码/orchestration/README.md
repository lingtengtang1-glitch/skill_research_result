# 02-核心源码 / orchestration

**具体的人工编排实现**（业务代码）。每个类就是一个可运行的任务链。

## 五个类

| 类 | 任务名 | 内容 | 演示价值 |
|---|---|---|---|
| `CourtFormFillingIteration` | `court-form-filling-iteration` | **v1 → v2 → v3 三次迭代** | ⭐ 展示失败报告如何驱动修复 |
| `CourtFormFillingTask` | `court-form-filling` | 正确的填表链路（4 步） | 展示完整通过的任务 |
| `CourtFormFillingBrokenTask` | `court-form-filling-broken` | 故意写错的三类问题 | 展示报告的分类能力 |
| `PptxFormattingTask` | `pptx-reference-formatting` | 盘点 → 改 JSON → 替换 → 回读 | 展示 PPT 编辑链路 |
| `PowerliftingTask` | `powerlifting-coef-calc` | DOTS 公式 + xlsx 重算 | 展示纯计算 + 文件重算 |

## 一个编排长什么样

```java
@Component
public class MyTask implements TaskOrchestration {

    public String name()  { return "my-task"; }
    public String title() { return "我的编排"; }

    public ChainReport run() throws Exception {
        File work = new File(new File(SkillPaths.root(), "reports"), name());
        work.mkdirs();

        ChainRecorder rec = new ChainRecorder(name(), "v1");   // 第二个参数是版本号

        rec.step("n1-检查", "pdf", pdf, () -> ....checkFillable(pdf));
        rec.step("n2-导出", "pdf", pdf, () -> ....extractFields(pdf, json));
        rec.stepOk("n3-映射", "mapping", json, "已填 12 个字段");
        rec.step("n4-填表", "pdf", filledJson, () -> ....fillForm(pdf, filledJson, out));

        ChainReport report = rec.report();
        rec.writeReports(work);
        return report;
    }
}
```

`ChainRecorder` 提供的四个方法：

| 方法 | 用途 |
|---|---|
| `step(节点名, 技能名, 输入描述, lambda)` | 执行并记录；**失败不中断**，返回 null |
| `stepOk(...)` | 手动记一次成功（如人工判断环节） |
| `stepFailed(...)` | 手动记一次失败 |
| `newBranch()` | 断开与上一步的上下游关系（独立步骤专用） |

## 为什么独立成一个包

- `flow/Run/code/FlowCodeRun.java` 是**流程引擎的组件**（与 `flow-run.json` 成对），归 FlowScan 管理
- 手写编排是业务代码，混进去将来重生成流程时容易混淆
- 独立目录让"框架代码"和"业务代码"边界清晰

## v1 → v3 的关键差异

| 版本 | 差异点 |
|---|---|
| v1 | 输入用相对路径 → 找不到文件 |
| v2 | 路径改绝对，但"填表"排在"导出字段"之前 → 字段文件还不存在 |
| v3 | 路径 + 顺序都正确，并补了"案件信息 → 字段"的映射 → 通过 |

详见 `05-文档\v1-v3演进对照.md`。

## 怎么自己加一个

见 `05-文档\HOW-TO-ORCHESTRATE.md`。
