# 02-核心源码 / bridge

**Java 调用 Python 技能脚本的桥接层**。3 个类。

## 为什么需要这一层

数据集里的"技能"是 Python 脚本（pypdf / openpyxl / python-pptx …），
而编排引擎是 Java。必须有中间层把 Python 脚本包成 Java 可调用的方法。

## 三个类

| 类 | 职责 |
|---|---|
| `PythonBridge` | 起 Python 子进程，执行脚本或调用函数，捕获输出与异常 |
| `PythonSkillException` | 携带 Python 侧的完整 traceback（供报告归因） |
| `SkillPaths` | 解析技能数据目录，定位脚本/工具/样例文件 |

## 两种调用模式

数据集里的脚本有两种形态，所以桥接也做了两种：

### ① 脚本模式（脚本自己读 `sys.argv`）

```java
String out = PythonBridge.runScript(script, pdfPath);
// 等价于：python check_fillable_fields.py <pdfPath>
```

适用：`check_fillable_fields.py`、`unpack.py`、`inventory.py`、`replace.py`

### ② 函数模式（import 后调用函数）

```java
String ret = PythonBridge.callFunction(script, "write_field_info", pdfPath, outJsonPath);
```

适用：`extract_form_field_info.write_field_info(...)`、`fill_fillable_fields.fill_pdf_fields(...)`

函数模式用一个**内置的 Python 运行器**（Java 中以字符串形式保存，首次调用写临时文件），
因此不需要额外部署 .py 文件。

## 工程上处理了哪些坑

| 坑 | 处理 |
|---|---|
| Windows 默认 GBK 编码 | `-X utf8` + `PYTHONIOENCODING=utf-8` + Java 侧按 UTF-8 解码 |
| 子进程写满管道导致死锁 | `redirectErrorStream(true)` 合并 stderr，及时读取 |
| 脚本挂死 | 看门狗线程，超时 `destroyForcibly`（默认 120 秒，可配） |
| 相对路径解析错 | 工作目录设为脚本所在目录 |
| 异常类型在 traceback 末尾被截断 | `brief()` 保留头 200 + 尾 380 字符；`PythonSkillException` 另存完整 traceback |

## `SkillPaths` 的路径解析顺序

`skill-data` 根目录按以下优先级查找：

1. 系统属性 `-Dskill.dataset=<路径>`
2. 环境变量 `SKILL_DATASET`
3. 从 `user.dir` 逐级向上找 `skill-data`
4. 从 class 所在位置（`target/classes`）逐级向上找

所以不管在 IDEA 里从哪个模块目录启动，都能定位到数据目录。

常用方法：

```java
SkillPaths.root()                        // skill-data 目录
SkillPaths.script(任务, 技能, "x.py")     // 技能脚本
SkillPaths.tool("pdf_tables.py")         // 自建工具
SkillPaths.taskFile("任务名")             // 题面 md
```

## 调用示例与实测

完整调用示例见 `03-技能接线\`，技能接线状态见 `03-技能接线\WIRING-STATUS.md`。
