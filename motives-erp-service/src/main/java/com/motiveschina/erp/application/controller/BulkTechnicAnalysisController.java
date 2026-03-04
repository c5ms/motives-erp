package com.motiveschina.erp.application.controller;


import cn.hutool.json.JSONUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.motiveschina.erp.domain.bulk.technic.CraftBook;
import com.motiveschina.erp.domain.bulk.technic.CraftBookContentType;
import com.motiveschina.erp.domain.bulk.technic.CraftBookRepository;
import com.motiveschina.erp.framework.utils.CustomerCraftBookRule;
import com.motiveschina.erp.framework.utils.ExcelContentReader;
import com.motiveschina.erp.framework.utils.ExcelSheetContent;
import com.volcengine.ark.runtime.model.responses.common.ResponsesText;
import com.volcengine.ark.runtime.model.responses.common.ResponsesTextFormat;
import com.volcengine.ark.runtime.model.responses.common.ResponsesThinking;
import com.volcengine.ark.runtime.model.responses.constant.ResponsesConstants;
import com.volcengine.ark.runtime.model.responses.content.InputContentItemImage;
import com.volcengine.ark.runtime.model.responses.content.InputContentItemText;
import com.volcengine.ark.runtime.model.responses.item.ItemEasyMessage;
import com.volcengine.ark.runtime.model.responses.item.MessageContent;
import com.volcengine.ark.runtime.model.responses.request.CreateResponsesRequest;
import com.volcengine.ark.runtime.model.responses.request.ResponsesInput;
import com.volcengine.ark.runtime.model.responses.response.ResponseObject;
import com.volcengine.ark.runtime.service.ArkService;
import org.apache.poi.hssf.usermodel.HSSFClientAnchor;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFTextbox;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFClientAnchor;
import org.apache.poi.xssf.usermodel.XSSFDrawing;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFTextBox;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@Deprecated
public class BulkTechnicAnalysisController {

    private final CraftBookRepository craftBookRepository;
    //todo 可能解析的多个空数据，后面优化,还有 List<ExcelSheetContent> list = 很多重复的数据考虑 过滤
    @GetMapping("technicAnalysis.upload")
    public void upload() {
        try (InputStream inputStream = Files.newInputStream(Paths.get("D:\\蒙迪夫\\工艺单\\一部-单晓\\test\\PEERLESS_TAGE--TAEG   BOOK S26.xls"))) {
            List<ExcelSheetContent> list = ExcelContentReader.read(inputStream);
            list = CustomerCraftBookRule.PEERLESS_TAGE_RULE(list);
            for (ExcelSheetContent sheetContent : list) {
                String sheetName = sheetContent.getSheetName();
                CraftBook textRow = new CraftBook();
                textRow.setSheetName(sheetName);
                List<String> textContent = new ArrayList<>();
                if (sheetContent.getTextRows() != null) {
                    for (List<String> row : sheetContent.getTextRows()) {
                        if (row == null || row.isEmpty()) {
                            continue;
                        }
                        String line = String.join(" ", row);
                        if (!line.isEmpty()) {
                            textContent.add(line);
                        }
                    }
                }
                textRow.setTextContent(textContent);
                textRow.setImageContent("[]");
                textRow.setContentType(CraftBookContentType.TEXT);
                textRow.setStatus(false);
                craftBookRepository.save(textRow);
                if (sheetContent.getImages() != null) {
                    sheetContent.getImages().forEach(img -> {
                        if (img.getData() != null) {
                            CraftBook imageRow = new CraftBook();
                            imageRow.setSheetName(sheetName);
                            imageRow.setTextContent(new ArrayList<>());
                            String mime = img.getContentType() != null ? img.getContentType() : "image/png";
                            imageRow.setImageContent("data:" + mime + ";base64," + Base64.getEncoder().encodeToString(img.getData()));
                            imageRow.setContentType(CraftBookContentType.IMAGE);
                            imageRow.setStatus(false);
                            craftBookRepository.save(imageRow);
                        }
                    });
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    //空内容 不调用AI了
    @GetMapping("technicAnalysis.translation")
    public void translation() {
        List<CraftBook> list = craftBookRepository.findAll();
        for (CraftBook item : list) {
            if (item.getContentType() == CraftBookContentType.TEXT&&!item.getTextContent().isEmpty()) {
                System.out.printf("开始TEXT");
                List<String> translated = aiToText(item);
                item.setTranslatedTextContent(translated);
                item.setStatus(true);
                craftBookRepository.save(item);
            } else if (item.getContentType() == CraftBookContentType.IMAGE&&!item.getImageContent().isEmpty()) {
                System.out.printf("开始IMAGE");
                List<String> translated = aiToImage(item);
                item.setTranslatedImageContent(translated);
                item.setStatus(true);
                craftBookRepository.save(item);
            }
        }
    }

    @GetMapping("technicAnalysis.printTranslated")
    public List<Map<String, Object>> printTranslated() {
        List<CraftBook> list = craftBookRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        List<TranslatedData> exports = new ArrayList<>();
        for (CraftBook item : list) {
            if (item.getStatus()) {
                Long id = item.getId();
                String sheetName = item.getSheetName();
                List<String> translatedText = item.getTranslatedTextContent();
                List<String> formattedText = new ArrayList<>();
                if (translatedText != null && !translatedText.isEmpty()) {
                    for (String raw : translatedText) {
                        if (raw != null && raw.contains("\"output\"")) {
                            formattedText.addAll(parseTextArrayFromArkResponse(raw));
                        } else if (raw != null) {
                            formattedText.add(raw);
                        }
                    }
                }
                List<String> translatedImage = item.getTranslatedImageContent();
                List<String> formattedImage = new ArrayList<>();
                if (translatedImage != null && !translatedImage.isEmpty()) {
                    for (String raw : translatedImage) {
                        if (raw != null && raw.contains("\"output\"")) {
                            formattedImage.addAll(parseTextArrayFromArkResponse(raw));
                        } else if (raw != null) {
                            formattedImage.add(raw);
                        }
                    }
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", id);
                row.put("sheetName", sheetName);
                row.put("translatedTextFormatted", formattedText);
                row.put("translatedImageFormatted", formattedImage);
                result.add(row);

                if (!formattedText.isEmpty()) {
                    exports.add(new TranslatedData(sheetName, CraftBookContentType.TEXT, formattedText));
                }
                if (!formattedImage.isEmpty()) {
                    exports.add(new TranslatedData(sheetName, CraftBookContentType.IMAGE, formattedImage));
                }
            }
        }
        writeTranslationsToExcel(exports);
        return result;
    }

//    @GetMapping("technicAnalysis.exportImages")
//    public void exportImages() {
//        List<CraftBook> list = craftBookRepository.findAll();
//        for (CraftBook item : list) {
//            if (item.getId() == null || item.getId() <= 25L) {
//                continue;
//            }
//            if (item.getContentType() != CraftBookContentType.IMAGE) {
//                continue;
//            }
//            String imageContent = item.getImageContent();
//            if (imageContent == null || imageContent.isEmpty()) {
//                continue;
//            }
//            List<String> dataUrls = JSONUtil.toList(imageContent, String.class);
//            for (String dataUrl : dataUrls) {
//                if (dataUrl == null || !dataUrl.contains("base64,")) {
//                    continue;
//                }
//                String base64 = dataUrl.substring(dataUrl.indexOf("base64,") + 7);
//                byte[] bytes = Base64.getDecoder().decode(base64);
//                try {
//                    java.nio.file.Files.write(
//                        java.nio.file.Paths.get("D:\\蒙迪夫\\工艺单\\一部-单晓\\test1\\" + item.getId() + "_" + System.nanoTime() + ".png"),
//                        bytes
//                    );
//                } catch (IOException e) {
//                    throw new RuntimeException(e);
//                }
//            }
//        }
//    }

    private List<String> aiToText(CraftBook book){
        ArkService arkService = ArkService.builder().apiKey("448187b9-88e4-4476-8614-80051fe91a93").baseUrl("https://ark.cn-beijing.volces.com/api/v3").build();

        CreateResponsesRequest request = CreateResponsesRequest.builder()
            .model("doubao-seed-1-6-flash-250615")
            //.model("doubao-seed-1-8-251228")
            .input(ResponsesInput.builder().addListItem(
                ItemEasyMessage.builder().role(ResponsesConstants.MESSAGE_ROLE_USER).content(
                    MessageContent.builder()
                        .addListItem(InputContentItemText.builder().text(JSONUtil.toJsonStr(book.getTextContent())).build())
                        .addListItem(InputContentItemText.builder().text(promptText).build())
                        .build()
                ).build()
            ).build())
            .thinking(ResponsesThinking.builder().type(ResponsesConstants.THINKING_TYPE_DISABLED).build())
            .text(ResponsesText.builder().format(ResponsesTextFormat.builder().type(ResponsesConstants.TEXT_TYPE_JSON_OBJECT).build()).build())
            .build();
        ResponseObject resp = arkService.createResponse(request);
        arkService.shutdownExecutor();
        //String json = JSONUtil.toJsonStr(resp);
        return List.of(JSONUtil.toJsonStr(resp));
    }

    private List<String> aiToImage(CraftBook book){
        ArkService arkService = ArkService.builder().apiKey("448187b9-88e4-4476-8614-80051fe91a93").baseUrl("https://ark.cn-beijing.volces.com/api/v3").build();

        CreateResponsesRequest request = CreateResponsesRequest.builder()
            .model("doubao-seed-1-6-flash-250615")
            .input(ResponsesInput.builder().addListItem(
                ItemEasyMessage.builder().role(ResponsesConstants.MESSAGE_ROLE_USER).content(
                    MessageContent.builder()
                        .addListItem(InputContentItemImage.builder().imageUrl(book.getImageContent()).build())
                        .addListItem(InputContentItemText.builder().text(promptImage).build())
                        .build()
                ).build()
            ).build())
            .thinking(ResponsesThinking.builder().type(ResponsesConstants.THINKING_TYPE_DISABLED).build())
            .text(ResponsesText.builder().format(ResponsesTextFormat.builder().type(ResponsesConstants.TEXT_TYPE_JSON_OBJECT).build()).build())
            .build();
        ResponseObject resp = arkService.createResponse(request);
        arkService.shutdownExecutor();
        //String json = JSONUtil.toJsonStr(resp);
        return List.of(JSONUtil.toJsonStr(resp));
    }

    private List<String> parseTextArrayFromArkResponse(String json) {
        if (json == null || json.isEmpty()) {
            return new ArrayList<>();
        }
        try {
            JSONObject root = JSONUtil.parseObj(json);
            JSONArray output = root.getJSONArray("output");
            if (output == null || output.isEmpty()) {
                return new ArrayList<>();
            }
            JSONObject firstOutput = output.getJSONObject(0);
            JSONArray content = firstOutput.getJSONArray("content");
            if (content == null || content.isEmpty()) {
                return new ArrayList<>();
            }
            JSONObject firstContent = content.getJSONObject(0);
            String text = firstContent.getStr("text");
            if (text == null || text.isEmpty()) {
                return new ArrayList<>();
            }
            JSONArray textArray = JSONUtil.parseArray(text);
            List<String> result = JSONUtil.toList(textArray, String.class);
            List<String> cleaned = new ArrayList<>(result.size());
            for (String item : result) {
                if (item == null) {
                    cleaned.add(null);
                } else {
                    cleaned.add(item.replace("\\\"", "\""));
                }
            }
            return cleaned;
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse Ark response", e);
        }
    }

    private static final int RIGHT_AREA_GAP_COLS = 2;
    private static final int TEXTBOX_COLS = 6;
    private static final int TEXTBOX_ROWS = 5;
    private static final int TEXTBOX_VERTICAL_GAP = 2;

    private void writeTranslationsToExcel(List<TranslatedData> exports) {
        if (exports == null || exports.isEmpty()) {
            return;
        }
        String inputPath = "D:\\蒙迪夫\\工艺单\\一部-单晓\\test\\PEERLESS_TAGE--TAEG   BOOK S26.xls";
        String outputPath = "D:\\蒙迪夫\\工艺单\\一部-单晓\\test\\PEERLESS_TAGE--TAEG   BOOK S26_translated.xls";
        try (InputStream in = Files.newInputStream(Paths.get(inputPath))) {
            Workbook workbook;
            if (inputPath.toLowerCase().endsWith("xlsx")) {
                workbook = new XSSFWorkbook(in);
            } else {
                workbook = new HSSFWorkbook(in);
            }

            Map<String, SheetWriteCursor> cursorMap = new HashMap<>();

            for (TranslatedData data : exports) {
                String sheetName = data.getSheetName();
                Sheet sheet = workbook.getSheet(sheetName);
                if (sheet == null) {
                    continue;
                }
                SheetWriteCursor cursor = cursorMap.computeIfAbsent(sheetName, s -> {
                    int lastCol = getSheetRightBoundary(sheet);
                    int startCol = lastCol < 0 ? 0 : lastCol + RIGHT_AREA_GAP_COLS;
                    return new SheetWriteCursor(startCol, 0);
                });
                int col = cursor.startCol;
                int rowIndex = cursor.nextRow;
                if (data.getType() == CraftBookContentType.TEXT) {
                    for (String line : data.getLines()) {
                        if (line == null || line.isEmpty()) {
                            continue;
                        }
                        Row row = sheet.getRow(rowIndex);
                        if (row == null) {
                            row = sheet.createRow(rowIndex);
                        }
                        Cell cell = row.getCell(col);
                        if (cell == null) {
                            cell = row.createCell(col);
                        }
                        cell.setCellValue(line);
                        rowIndex++;
                    }
                    rowIndex++;
                } else if (data.getType() == CraftBookContentType.IMAGE) {
                    String text = String.join("\n", data.getLines());
                    if (!text.isEmpty()) {
                        if (sheet instanceof HSSFSheet) {
                            HSSFSheet hssfSheet = (HSSFSheet) sheet;
                            var drawing = hssfSheet.getDrawingPatriarch();
                            if (drawing == null) {
                                drawing = hssfSheet.createDrawingPatriarch();
                            }
                            HSSFClientAnchor anchor = new HSSFClientAnchor(
                                0, 0, 0, 0,
                                (short) col, rowIndex,
                                (short) (col + TEXTBOX_COLS), rowIndex + TEXTBOX_ROWS
                            );
                            HSSFTextbox textbox = drawing.createTextbox(anchor);
                            textbox.setString(new HSSFRichTextString(text));
                        } else if (sheet instanceof XSSFSheet) {
                            XSSFSheet xssfSheet = (XSSFSheet) sheet;
                            XSSFDrawing drawing = xssfSheet.createDrawingPatriarch();
                            XSSFClientAnchor anchor = new XSSFClientAnchor(
                                0, 0, 0, 0,
                                (short) col, rowIndex,
                                (short) (col + TEXTBOX_COLS), rowIndex + TEXTBOX_ROWS
                            );
                            XSSFTextBox textbox = drawing.createTextbox(anchor);
                            textbox.setText(text);
                        }
                        rowIndex += TEXTBOX_ROWS + TEXTBOX_VERTICAL_GAP;
                    }
                }
                cursor.nextRow = rowIndex;
            }

            try (OutputStream out = Files.newOutputStream(Paths.get(outputPath))) {
                workbook.write(out);
            }
            workbook.close();
        } catch (IOException e) {
            throw new RuntimeException("写回翻译内容到 Excel 失败", e);
        }
    }

    /** 返回当前 sheet 已使用区域的右边界（0-based 最大列号），无数据返回 -1 */
    private int getSheetRightBoundary(Sheet sheet) {
        int firstRow = sheet.getFirstRowNum();
        int lastRow = sheet.getLastRowNum();
        int lastCol = -1;
        for (int r = firstRow; r <= lastRow; r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                continue;
            }
            int cellEnd = row.getLastCellNum();
            if (cellEnd > 0) {
                int maxCol = cellEnd - 1;
                for (int c = maxCol; c >= 0; c--) {
                    Cell cell = row.getCell(c);
                    if (cell != null && !isCellBlank(cell)) {
                        if (c > lastCol) {
                            lastCol = c;
                        }
                        break;
                    }
                }
            }
        }
        return lastCol;
    }

    private boolean isCellBlank(Cell cell) {
        if (cell == null) {
            return true;
        }
        if (cell.getCellType() == CellType.BLANK) {
            return true;
        }
        String v = cell.toString();
        return v == null || v.trim().isEmpty();
    }

    private static class SheetWriteCursor {
        final int startCol;
        int nextRow;

        SheetWriteCursor(int startCol, int nextRow) {
            this.startCol = startCol;
            this.nextRow = nextRow;
        }
    }

    private static class TranslatedData {
        private final String sheetName;
        private final CraftBookContentType type;
        private final List<String> lines;

        private TranslatedData(String sheetName, CraftBookContentType type, List<String> lines) {
            this.sheetName = sheetName;
            this.type = type;
            this.lines = lines;
        }

        public String getSheetName() {
            return sheetName;
        }

        public CraftBookContentType getType() {
            return type;
        }

        public List<String> getLines() {
            return lines;
        }
    }

    private static String promptText = "【角色】你是专业的服装外贸公司翻译人员，精通服装设计工艺单的中英双语行业标准术语。\n" +
        "【任务】\n" +
        "1. 分析我提供的服装设计工艺单内容字段前后关系，按照外贸服装生产行业标准术语完成中文翻译；\n" +
        "2. 翻译后需将原文英语用括号紧跟在译文后；\n" +
        "4. 严格禁止：基于常识、行业惯例、逻辑推导填充任何原文不存在的信息，仅转换已有内容；\n" +
        "5. 输出格式：仅返回JSON，JSON结构为[\"译文1(原文1)\",\"译文2(原文2)...\"]，无任何额外文字、解释或格式说明。\n" +
        "【约束】\n" +
        "- 只总结翻译、不扩写、不删减原文语义；\n" +
        "- 输出仅保留JSON，不要存在转义符。";



    private static String promptImage = "【角色】你是专业的服装外贸公司翻译人员，精通服装设计工艺单的中英双语行业标准术语。\n" +
        "【任务】\n" +
        "1. 首先对传入的base64格式图片进行精准OCR识别，仅提取图片中所有的英文内容，不添加任何额外信息；\n" +
        "2. 分析识别出的服装设计工艺单英文内容字段前后关系，按照外贸服装生产行业标准术语完成中文翻译；\n" +
        "3. 翻译后需将原文英语用括号紧跟在译文后；\n" +
        "4. 严格禁止：基于常识、行业惯例、逻辑推导填充任何原文不存在的信息，仅转换已有内容；\n" +
        "5. 输出格式：仅返回JSON，JSON结构为[\"译文1(原文1)\",\"译文2(原文2)...\"]，无任何额外文字、解释或格式说明。\n" +
        "【约束】\n" +
        "- 只总结翻译、不扩写、不删减原文语义；\n" +
        "- OCR识别需覆盖图片中所有可见英文文本，无遗漏、无错识别；\n" +
        "- 输出仅保留JSON，不要存在转义符。";

}
