# 02-核心源码

本目录是**报告生成方案的核心代码摘录**（从完整工程 `rsi-skill-spring-boot` 中复制），
用于说明方案是怎么实现的。


## 五个子包与职责

```
02-核心源码\
├─ report\          报告模型 + 规则引擎 + 渲染器
├─ bridge\          Java 调用 Python 技能的桥
├─ task\            任务接口
├─ orchestration\   具体编排实现
└─ web\             HTTP 接口与 FLOW_RUN 入口
```

## 每个子包

| 子包 | 总结 |
|---|---|
| `report\` | 把"执行事实"变成"诊断结论"的规则引擎 |
| `bridge\` | 让 Java 能直接调用数据集里的 Python 技能脚本 |
| `task\` | 让新写的编排被发现、被前端列出并触发 |
| `orchestration\` | 人写的编排：按顺序调技能，用 ChainRecorder 记录 |
| `web\` | 对外暴露"列出任务 / 运行任务 / 拿报告"的接口 |