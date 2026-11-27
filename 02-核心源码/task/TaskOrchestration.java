package com.horsecoder.common.whuTalent.core.flow.task;

import com.horsecoder.common.whuTalent.core.flow.report.ChainReport;

/**
 * 一个可被前端触发的人工编排任务。
 * <p>
 * 用法：写一个类实现本接口并加 {@code @Component}，
 * 它就会自动出现在前端的任务下拉框里，点运行即可执行并返回报告。
 * <p>
 * 示例：
 * <pre>
 * &#64;Component
 * public class MyTask implements TaskOrchestration {
 *     public String name() { return "my-task"; }
 *     public String title() { return "我的任务"; }
 *     public ChainReport run() throws Exception {
 *         ChainRecorder rec = new ChainRecorder("my-task", "try-01");
 *         rec.step("n1", "pdf", path, () -&gt; FlowCodeSkillXxx.checkFillable(path));
 *         return rec.report();
 *     }
 * }
 * </pre>
 */
public interface TaskOrchestration {

    /** 唯一标识（前端用它指定要跑哪个任务） */
    String name();

    /** 展示名称 */
    String title();

    /** 执行编排并返回报告 */
    ChainReport run() throws Exception;
}
