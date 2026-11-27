package com.horsecoder.common.whuTalent.core.flow.orchestration;

import com.horsecoder.common.whuTalent.core.flow.Skill.code.FlowCodeSkillCourtFormFillingPdf;
import com.horsecoder.common.whuTalent.core.flow.bridge.SkillPaths;
import com.horsecoder.common.whuTalent.core.flow.report.ChainRecorder;
import com.horsecoder.common.whuTalent.core.flow.report.ChainReport;
import com.horsecoder.common.whuTalent.core.flow.task.TaskOrchestration;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * 演示用：故意写错的 court-form-filling 编排。
 * <p>
 * 用来观察报告如何定位问题：
 * <ul>
 *   <li>n1：输入文件不存在（路径写错）</li>
 *   <li>n2：延续 n1 的结果，必然因上游失败而失败</li>
 *   <li>n3：独立步骤但参数为空（newBranch 断开，不与前面混淆）</li>
 * </ul>
 */
@Component
public class CourtFormFillingBrokenTask implements TaskOrchestration {

    public String name() {
        return "court-form-filling-broken";
    }

    public String title() {
        return "填表（故意出错，演示报告）";
    }

    public ChainReport run() throws Exception {
        File work = new File(new File(SkillPaths.root(), "reports"), name());
        work.mkdirs();

        String missing = new File(SkillPaths.root(), "samples/no-such-form.pdf").getAbsolutePath();
        String fieldsJson = new File(work, "fields.json").getAbsolutePath();
        String outPdf = new File(work, "filled.pdf").getAbsolutePath();

        ChainRecorder rec = new ChainRecorder(name(), name() + "-" + System.currentTimeMillis());

        // 路径写错
        rec.step("n1-导出字段", "pdf", missing,
                () -> FlowCodeSkillCourtFormFillingPdf.extractFields(missing, fieldsJson));

        // 上游失败，这里也必然失败
        rec.step("n2-生成PDF", "pdf", fieldsJson,
                () -> FlowCodeSkillCourtFormFillingPdf.fillForm(missing, fieldsJson, outPdf));

        // 独立问题：参数为空
        rec.newBranch();
        rec.step("n3-检查可填", "pdf", "",
                () -> FlowCodeSkillCourtFormFillingPdf.checkFillable(""));

        ChainReport report = rec.report();
        rec.writeReports(work);
        return report;
    }
}
