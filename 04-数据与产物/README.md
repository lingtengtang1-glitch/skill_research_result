# 04-数据与产物

本目录存放**真实任务的数据与产物**，用于证明技能链路确实处理了真实文件，而不是空跑。

## 三个文件是一条链

```
sc100-blank.pdf（输入，不在本目录）
        │
        │  ① extractFields(pdf, outJson)
        ▼
fields.json                  ← 从 PDF 解析出的 103 个表单字段
        │
        │  ② 人工/程序填入 value（案件信息）
        ▼
fields-filled.json           ← 带值的字段清单
        │
        │  ③ fillForm(pdf, filledJson, outPdf)
        ▼
sc100-filled.pdf             ← 最终产物：填好的加州小额诉讼表格
```

## 逐个说明

### `fields.json`（22.1 KB）

由技能脚本 `extract_form_field_info.write_field_info(pdf, out)` 生成。

结构：数组，每个元素是一个可填字段：

```json
{
  "field_id": "SC-100[0].Page1[0].CaptionRight[0].County[0].CourtInfo[0]",
  "type": "text",
  "page": 1,
  "rect": [400.175, 516.636, 574.704, 583.956]
}
```

| 字段 | 含义 |
|---|---|
| `field_id` | 表单字段的完整层级路径（最后一段是可读名，如 `CourtInfo`） |
| `type` | `text` / `checkbox` / `radio` 等 |
| `page` | 第几页 |
| `rect` | 页面坐标，可用于校验位置 |

**作用**：它是"技能之间传数据"的载体——导出字段和填表是两个独立的 Python 函数，
没有共享内存，只能通过文件交接。

### `fields-filled.json`（14.6 KB）

在 `fields.json` 基础上，给需要填的字段加 `value`：

```json
{
  "field_id": "...County[0].CourtInfo[0]",
  "type": "text",
  "page": 1,
  "rect": [...],
  "value": "Santa Clara"
}
```

**加 value 这一步是"判断"，不是技能**：技能只负责"按给定值填"，不负责"决定填什么"。
实际研究中这一步可由人完成，或由 LLM 依据案件描述生成。

### `sc100-filled.pdf`（426 KB）

技能 `fill_pdf_fields(blank, filledJson, out)` 的产物。

已写入的字段（11 个）：

```
CourtInfo             = Santa Clara
CaseName              = Joyce He v. Zhi Chen
PlaintiffName1        = Joyce He
PlaintiffPhone1       = 412-588-6066
PlaintiffAddress1     = 655 S Fair Oaks Ave
PlaintiffAddress2     = Sunnyvale, CA 94086
DefendantName1        = Zhi Chen
DefendantPhone1       = 512-565-8878
DefendantAddress1     = 299 W Washington Ave
DefendantAddress2     = Sunnyvale, CA 94086
PlaintiffClaimAmount1 = 1500
```

## 与报告的关系

这三个文件是**任务的业务数据**；报告（`01-报告样例\`）是**编排的诊断数据**。
两者独立：即使填表失败，报告依然会生成并指出失败原因。
