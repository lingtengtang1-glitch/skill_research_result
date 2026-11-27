# 02-核心源码

本目录是**报告生成方案的核心代码摘录**（从完整工程 `rsi-skill-spring-boot` 中复制），
用于说明方案是怎么实现的。

> 注意：这是**摘录**，不构成可独立编译的工程。完整工程含 Maven 配置、Spring 启动类、技能实现等。

## 五个子包与职责

```
02-核心源码\
├─ report\          报告模型 + 规则引擎 + 渲染器（方案主体，8 个类）
├─ bridge\          Java 调用 Python 技能（3 个类）
├─ task\            任务接口 + 自动注册表（2 个类）
├─ orchestration\   具体编排实现（5 个类，含 v1→v3 迭代演示）
└─ web\             HTTP 接口与 FLOW_RUN 入口（2 个类）
```

## 依赖关系

```
web\FlowCodeRun  ──┐
web\TaskController─┴──► task\TaskRegistry ──► task\TaskOrchestration（接口）
                                                    ▲
                                                    │ 实现
                                        orchestration\CourtFormFillingIteration 等
                                                    │
                                                    ▼
                                            report\ChainRecorder
                                                    │ 记录
                                                    ▼
                                            report\ChainRun
                                                    │ 输入
                                                    ▼
                                            report\ReportGenerator ──► report\ChainReport
                                                                              │
                                                                              ▼
                                                                     report\ReportRenderer
                                                                              │
                                                                     txt / json 报告

orchestration\* ──► Skills 技能类 ──► bridge\PythonBridge ──► Python 脚本
                                    └► bridge\SkillPaths（路径解析）
```

## 一句话概括每个子包

| 子包 | 一句话 |
|---|---|
| `report\` | 把"执行事实"变成"诊断结论"的规则引擎 |
| `bridge\` | 让 Java 能直接调用数据集里的 Python 技能脚本 |
| `task\` | 让新写的编排被 Spring 自动发现、被前端列出并触发 |
| `orchestration\` | 人写的编排：按顺序调技能，用 ChainRecorder 记录 |
| `web\` | 对外暴露"列出任务 / 运行任务 / 拿报告"的接口 |

## 建议阅读顺序

1. `report\README.md` —— 先懂报告怎么生成
2. `orchestration\README.md` —— 再看编排怎么写
3. `bridge\README.md` —— 最后看技能怎么被调用

## 与交付包其他目录的关系

- 报告的实际输出 → `01-报告样例\`
- 技能接入状态与示例 → `03-技能接线\`
- 原理讲解 → `05-文档\报告生成原理.md`
- 可复现性证据 → `06-实验证据\`
