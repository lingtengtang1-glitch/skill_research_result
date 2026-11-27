# 01-报告样例

本目录存放**方案实际产出的报告文件**，是整个交付包最直接的证据。

## 里面是什么

| 子目录 | 内容 |
|---|---|
| `失败报告\` | 编排有错时的报告（v1、v2） |
| `通过报告\` | 编排正确时的报告（v3、独立任务 court-form-filling） |

## 两种文件格式

每个报告都有两个版本，**内容一致，格式不同**：

| 文件 | 给谁看 | 说明 |
|---|---|---|
| `*.report.txt` | 人 | 纯文本，列对齐，直接阅读 |
| `*.report.json` | 程序 | 结构化，字段 `verdict / summary / findings[] / nodeTable[]` |

两者都是由内存中的同一个 `ChainReport` 对象渲染出来的（见 `02-核心源码\report\ReportRenderer.java`），
不存在"先 txt 再转 json"的流程。

## 文件名规则

```
<版本>.report.txt
<版本>.report.json
```

版本号就是 `ChainRecorder` 的第二个参数：

```java
ChainRecorder rec = new ChainRecorder("任务名", "v1");   // → v1.report.txt
```
