# 03-技能接线

**"技能如何变成可编排的 Java 方法"** 的材料：一个真实技能类的代码、对应的流程定义、以及全部技能的接线状态。

## 里面的文件

| 文件 | 说明 |
|---|---|
| `WIRING-STATUS.md` | 21 个技能的接线状态总表（哪些能调、调哪个脚本、哪些只有说明书） |
| `FlowCodeSkillCourtFormFillingPdf.java` | 一个真实的技能类（PDF 填表），展示"技能 → Java 方法"的写法 |
| `flow-skill-court-form-filling--pdf.json` | 该技能对应的流程定义（供流程引擎调度） |

## 技能的三层结构

```
数据集的技能                       Java 侧                       流程引擎
┌──────────────────┐      ┌──────────────────────┐      ┌─────────────────────┐
│ SKILL.md 说明书   │      │ FlowCodeSkill*.java  │      │ flow-skill-*.json   │
│ scripts/*.py     │◄─────│  （调用桥接）         │◄─────│  node.reference 指向 │
└──────────────────┘      └──────────────────────┘      └─────────────────────┘
     技能本体                     执行体（适配器）              编排定义
```

- **技能本体**：Python 脚本 + 说明书，在 `skill-data\dataset\skills\`
- **执行体**：Java 类，让技能能被 Java 编排代码直接调用
- **编排定义**：JSON，让技能能被流程引擎当作节点调度

## 一个技能类暴露两类方法

以 `FlowCodeSkillCourtFormFillingPdf` 为例：

```java
// ① 手动编排用：静态方法，直接调、有返回值
public static String checkFillable(String pdfPath) throws PythonSkillException
public static String extractFields(String pdfPath, String outJsonPath) throws PythonSkillException
public static String fillForm(String pdfPath, String fieldsJsonPath, String outPdfPath) throws PythonSkillException

// ② 流程引擎用：@Flow 注解的方法，把结果注册进引擎
@Flow("FLOW_CODE_SKILL_COURT_FORM_FILLING_PDF")
public void flowCodeSkillCourtFormFillingPdf(String input)
```

你写编排时用 ①；如果走画布/流程引擎则用 ②。

## 接线状态概览（详见 `WIRING-STATUS.md`）

| 状态 | 数量 | 说明 |
|---|---|---|
| ✅ 已接线并实测通过 | 13 | 3×pdf、1×docx、3×pptx、3×xlsx、powerlifting、file-organizer、senior-data |
| ⏳ 待接线 | 1 | `planning-with-files`（仅 `.sh`） |
| ⛔ 无脚本 | 7 | 技能本体只有说明书，需自行实现 |

## 文件命名规则

```
flow-skill-<任务>--<技能>.json       ← 流程定义
FlowCodeSkill<任务><技能>.java       ← 执行体
FLOW_SKILL_<任务>_<技能>             ← 流程 id
FLOW_CODE_SKILL_<任务>_<技能>        ← 代码引用 id
FLOW_NODE_SKILL_<任务>_<技能>        ← 节点 id
```

注意：**流程 id 带域名前缀，节点 id 与 reference 必须是裸名**，否则启动装配会失败。
