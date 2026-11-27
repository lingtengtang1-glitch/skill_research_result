# 02-核心源码 / task

**任务接口与自动注册表**。2 个类，解决"新写的编排如何被系统发现并触发"。

## 两个类

| 类 | 职责 |
|---|---|
| `TaskOrchestration` | 接口：`name()` / `title()` / `run()` |
| `TaskRegistry` | Spring 组件：启动时收集所有实现，按名字查找 |

## 工作机制

```java
public interface TaskOrchestration {
    String name();                  // 唯一标识（前端传这个）
    String title();                 // 下拉框显示文字
    ChainReport run() throws Exception;  // 执行编排，返回报告
}
```

注册表靠 Spring 自动注入：

```java
@Component
public class TaskRegistry {
    @Autowired(required = false)
    private List<TaskOrchestration> tasks;   // Spring 自动塞入所有实现

    @PostConstruct
    public void init() {
        for (TaskOrchestration t : tasks) byName.put(t.name(), t);
    }
}
```

因此**新增任务不需要改注册表、不需要改前端**，只要：

1. 写一个类实现 `TaskOrchestration`
2. 加上 `@Component`
3. 重启后端

任务就会自动出现在网页的下拉框里。

## 两条触发路径

| 路径 | 入口 | 说明 |
|---|---|---|
| 前端「运行」按钮 | `web\FlowCodeRun` | 从 `structure` 里取 `taskName`，查注册表执行 |
| 直接调接口 | `web\TaskController` | `POST /api/engine/task/run?name=xxx` |

两条路径最终都调用 `TaskOrchestration.run()`，返回同一个 `ChainReport`。

## 为什么用这种方式而不是配置文件

- 编排是 Java 代码，必须能调用强类型的方法（`FlowCodeSkillXxx.checkFillable(...)`）
- 用 Spring 扫描可以让"代码即配置"，避免维护一份任务清单
- 新增/删除任务不需要改动框架代码
