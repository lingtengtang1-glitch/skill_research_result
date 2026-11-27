package com.horsecoder.common.whuTalent.core.flow.orchestration;

import com.horsecoder.common.whuTalent.core.flow.Skill.code.FlowCodeSkillPowerliftingCoefCalcPowerlifting;
import com.horsecoder.common.whuTalent.core.flow.Skill.code.FlowCodeSkillPowerliftingCoefCalcXlsx;
import com.horsecoder.common.whuTalent.core.flow.bridge.SkillPaths;
import com.horsecoder.common.whuTalent.core.flow.report.ChainRecorder;
import com.horsecoder.common.whuTalent.core.flow.report.ChainReport;
import com.horsecoder.common.whuTalent.core.flow.task.TaskOrchestration;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 任务：powerlifting-coef-calc —— 计算 DOTS 系数并重算表格。
 * <p>
 * 编排：逐个选手算 DOTS（Java 实现）→ 重算成绩表（LibreOffice）。
 */
@Component
public class PowerliftingTask implements TaskOrchestration {

    public String name() {
        return "powerlifting-coef-calc";
    }

    public String title() {
        return "计算 DOTS 系数（公式 + 表格）";
    }

    public ChainReport run() throws Exception {
        File work = new File(new File(SkillPaths.root(), "reports"), name());
        work.mkdirs();

        String xlsx = new File(SkillPaths.root(), "samples/sample.xlsx").getAbsolutePath();
        String recalcDir = new File(work, "recalc").getAbsolutePath();

        ChainRecorder rec = new ChainRecorder(name(), name() + "-" + System.currentTimeMillis());

        rec.step("n1-男子83kg", "powerlifting", "M,83,600",
                () -> FlowCodeSkillPowerliftingCoefCalcPowerlifting.dotsText("M", 83, 600));

        rec.step("n2-女子60kg", "powerlifting", "F,60,400",
                () -> FlowCodeSkillPowerliftingCoefCalcPowerlifting.dotsText("F", 60, 400));

        rec.step("n3-重算成绩表", "xlsx", xlsx,
                () -> FlowCodeSkillPowerliftingCoefCalcXlsx.recalc(xlsx, recalcDir));

        ChainReport report = rec.report();
        rec.writeReports(work);
        return report;
    }
}
