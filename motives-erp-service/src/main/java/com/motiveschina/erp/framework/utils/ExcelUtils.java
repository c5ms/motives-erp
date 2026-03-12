package com.motiveschina.erp.framework.utils;

import lombok.experimental.UtilityClass;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.FileMagic;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.ss.util.SheetUtil;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Excel 工具类（基于 Apache POI）。
 *
 * <p>目标：
 * <ul>
 *     <li>提供 A1/AA10 这类 Excel 坐标方式操作单元格。</li>
 *     <li>聚焦通用能力：读写单元格、合并、样式、边框、区域读取等。</li>
 *     <li>尽量不引入除 POI 以外的第三方依赖。</li>
 * </ul>
 */
@UtilityClass
public class ExcelUtils {

    /**
     * 读取值时的数据类型约定。
     */
    public enum DataType {
        /**
         * 字符串（会尽量把数值转换成非科学计数法的字符串）。
         */
        string,
        /**
         * 日期（返回 {@link LocalDate}，若解析失败返回 null）。
         */
        date,
        /**
         * 数值（返回 {@link BigDecimal}，空单元格返回 null）。
         */
        decimal,
        /**
         * 公式（默认返回公式文本；如传入 evaluator，则返回计算后的结果）。
         */
        formula,
    }

    private static final Pattern A1_PATTERN = Pattern.compile("(?i)^\\s*([A-Z]+)\\s*(\\d+)\\s*$");

    /**
     * 读取 Excel 工作簿，会自动识别 XLS / XLSX。
     *
     * <p>注意：该方法会消费输入流，但不会主动关闭输入流（由调用方负责关闭）。</p>
     *
     * @param inputStream Excel 输入流
     * @return POI Workbook
     */
    public static Workbook readWorkbook(InputStream inputStream) throws IOException {
        InputStream prepared = FileMagic.prepareToCheckMagic(inputStream);
        FileMagic magic = FileMagic.valueOf(prepared);
        if (Objects.equals(magic, FileMagic.OLE2)) {
            return new HSSFWorkbook(prepared);
        }
        if (Objects.equals(magic, FileMagic.OOXML)) {
            return new XSSFWorkbook(prepared);
        }
        throw new IllegalArgumentException("不能识别的 Excel 类型");
    }

    /**
     * 从字节数组读取 Excel 工作簿。
     *
     * @param bytes Excel 字节
     * @return POI Workbook
     */
    public static Workbook readWorkbook(byte[] bytes) throws IOException {
        return readWorkbook(new ByteArrayInputStream(bytes));
    }

    /**
     * 将工作簿写入输出流。
     *
     * <p>注意：该方法不会关闭输出流（由调用方负责关闭）。</p>
     *
     * @param workbook 工作簿
     * @param outputStream 输出流
     */
    public static void writeWorkbook(Workbook workbook, OutputStream outputStream) throws IOException {
        workbook.write(outputStream);
    }

    /**
     * 将工作簿写入字节数组。
     *
     * @param workbook 工作簿
     * @return Excel bytes
     */
    public static byte[] toBytes(Workbook workbook) throws IOException {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            writeWorkbook(workbook, outputStream);
            return outputStream.toByteArray();
        }
    }

    /**
     * 创建公式计算器。
     *
     * @param workbook 工作簿
     * @return FormulaEvaluator
     */
    public static FormulaEvaluator createFormulaEvaluator(Workbook workbook) {
        return workbook.getCreationHelper().createFormulaEvaluator();
    }

    /**
     * 在工作页内按“单元格文本值”查找第一个匹配单元格（全表扫描）。
     *
     * @param sheet 工作页
     * @param flag 需要匹配的文本
     * @return 找到返回单元格，否则返回 null
     */
    public static Cell findCell(Sheet sheet, String flag) {
        for (Row row : sheet) {
            for (Cell cell : row) {
                String value = (String) getCellValue(cell, DataType.string);
                if (Objects.equals(flag, value)) {
                    return cell;
                }
            }
        }
        return null;
    }

    /**
     * 读取 Excel 工作簿。
     *
     * @param file Excel 文件
     * @return POI Workbook
     */
    public static Workbook readWorkbook(java.io.File file) throws IOException {
        try (InputStream is = new java.io.FileInputStream(file)) {
            return readWorkbook(is);
        }
    }

    /**
     * 读取 Excel 工作簿。
     *
     * @param filePath 文件路径
     * @return POI Workbook
     */
    public static Workbook readWorkbook(String filePath) throws IOException {
        return readWorkbook(new java.io.File(filePath));
    }

    /**
     * 读取一个区域为“行列表”，默认只在合并单元格的左上角放值，其它位置跳过。
     *
     * @param sheet 工作页
     * @param startCell A1 风格开始坐标
     * @param endCell A1 风格结束坐标（包含）
     * @return 行列表
     */
    public static List<List<String>> toRows(Sheet sheet, String startCell, String endCell) {
        CellPos start = cellNameToIndex(startCell);
        CellPos end = cellNameToIndex(endCell);
        return toRows(sheet, start.rowIndex, start.columnIndex, end.rowIndex, end.columnIndex, true);
    }

    /**
     * 读取一个区域为“行列表”。
     *
     * @param sheet 工作页
     * @param startRow 起始行（0-based，包含）
     * @param startCell 起始列（0-based，包含）
     * @param endRow 结束行（0-based，包含）
     * @param endCell 结束列（0-based，包含）
     * @param mergedTopLeftOnly 合并单元格是否只保留左上角
     * @return 行列表
     */
    public static List<List<String>> toRows(Sheet sheet, int startRow, int startCell, int endRow, int endCell, boolean mergedTopLeftOnly) {
        int normalizedStartRow = Math.max(0, startRow);
        int normalizedStartCell = Math.max(0, startCell);
        int normalizedEndRow = Math.max(normalizedStartRow, endRow);
        int normalizedEndCell = Math.max(normalizedStartCell, endCell);

        List<List<String>> table = new ArrayList<>();
        for (int rowIndex = normalizedStartRow; rowIndex <= normalizedEndRow; rowIndex++) {
            List<String> row = new ArrayList<>(normalizedEndCell - normalizedStartCell + 1);
            for (int colIndex = normalizedStartCell; colIndex <= normalizedEndCell; colIndex++) {
                CellRangeAddress mergedRegion = findMergedRegion(sheet, rowIndex, colIndex);
                if (mergedRegion == null) {
                    row.add((String) getCellValue(sheet, rowIndex, colIndex, DataType.string));
                    continue;
                }

                if (!mergedTopLeftOnly) {
                    row.add((String) getCellValue(sheet, mergedRegion.getFirstRow(), mergedRegion.getFirstColumn(), DataType.string));
                    continue;
                }

                if (rowIndex == mergedRegion.getFirstRow() && colIndex == mergedRegion.getFirstColumn()) {
                    row.add((String) getCellValue(sheet, rowIndex, colIndex, DataType.string));
                } else {
                    row.add(null);
                }
            }
            table.add(row);
        }
        return table;
    }

    /**
     * 读取整个 Sheet 的有效数据（跳过空值）。
     *
     * <p>返回 Map，Key 为单元格坐标（如 A1）或合并区域（如 A1:B2），Value 为单元格值。</p>
     * <p>合并单元格只输出一次（使用合并区域坐标），其覆盖的子单元格不再重复输出。</p>
     *
     * @param sheet 工作页
     * @return 坐标 -> 值
     */
    public static Map<String, Object> describeSheet(Sheet sheet) {
        return describeSheet(sheet, true);
    }

    /**
     * 读取整个 Sheet 的数据。
     *
     * @param sheet 工作页
     * @param skipEmpty 是否跳过空值
     * @return 坐标 -> 值
     */
    public static Map<String, Object> describeSheet(Sheet sheet, boolean skipEmpty) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (sheet == null) {
            return result;
        }

        // 记录已处理的单元格 (rowIndex_colIndex)
        Set<String> processed = new HashSet<>();

        // 1. 优先处理合并区域
        for (CellRangeAddress region : sheet.getMergedRegions()) {
            Object val = getCellValue(sheet, region.getFirstRow(), region.getFirstColumn(), DataType.string);
            if (skipEmpty && (val == null || val.toString().isBlank())) {
                // 即便是空值，只要是合并区域，也应该标记为已处理，避免后续重复读取子单元格
                markProcessed(region, processed);
                continue;
            }
            result.put(region.formatAsString(), val);
            markProcessed(region, processed);
        }

        // 2. 处理剩余单元格
        int lastRowNum = sheet.getLastRowNum();
        for (int r = 0; r <= lastRowNum; r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                continue;
            }
            int lastCellNum = row.getLastCellNum();
            for (int c = 0; c < lastCellNum; c++) {
                if (processed.contains(r + "_" + c)) {
                    continue;
                }
                Object val = getCellValue(sheet, r, c, DataType.string);
                if (skipEmpty && (val == null || val.toString().isBlank())) {
                    continue;
                }
                // 使用 CellReference 格式化坐标
                CellReference ref = new CellReference(r, c);
                result.put(ref.formatAsString(), val);
            }
        }
        return result;
    }

    private static void markProcessed(CellRangeAddress region, Set<String> processed) {
        for (int r = region.getFirstRow(); r <= region.getLastRow(); r++) {
            for (int c = region.getFirstColumn(); c <= region.getLastColumn(); c++) {
                processed.add(r + "_" + c);
            }
        }
    }

    /**
     * 规范化表头：trim 并去掉中间空格（包含全角空格）。
     *
     * @param header 原始表头
     * @return 规范化后的表头
     */
    public static String normalizeHeader(String header) {
        if (header == null) {
            return null;
        }
        return header.trim().replaceAll("\\s+", "").replace("\u3000", "");
    }

    /**
     * 构建表头映射：将指定行作为表头，返回「表头名 -> 列下标」。
     *
     * <p>同时会登记规范化表头（{@link #normalizeHeader(String)}）以兼容用户手工改表导致的空格差异。</p>
     *
     * <p>冲突策略：同名 key 已存在时，不覆盖（以首次出现为准）。</p>
     *
     * @param sheet 工作页
     * @param headerRowIndex 表头行索引（0-based）
     * @param maxColumns 最大扫描列数（避免无穷扫描）
     * @return 映射
     */
    public static Map<String, Integer> buildHeaderMap(Sheet sheet, int headerRowIndex, int maxColumns) {
        Map<String, Integer> map = new HashMap<>();
        if (sheet == null) {
            return map;
        }
        Row headerRow = sheet.getRow(headerRowIndex);
        if (headerRow == null) {
            return map;
        }

        int lastCellNum = headerRow.getLastCellNum();
        int scanColumns = lastCellNum > 0 ? lastCellNum : maxColumns;
        scanColumns = Math.max(0, Math.min(scanColumns, maxColumns));

        for (int i = 0; i < scanColumns; i++) {
            Cell cell = headerRow.getCell(i);
            if (cell == null) {
                continue;
            }
            String title = (String) getCellValue(cell, DataType.string);
            if (title == null || title.isBlank()) {
                continue;
            }
            String raw = title.trim();
            map.putIfAbsent(raw, i);
            String norm = normalizeHeader(raw);
            if (!norm.isEmpty()) {
                map.putIfAbsent(norm, i);
            }
        }
        return map;
    }

    /**
     * 构建表头映射（默认扫描 256 列）。
     *
     * @param sheet 工作页
     * @param headerRowIndex 表头行索引（0-based）
     * @return 映射
     */
    public static Map<String, Integer> buildHeaderMap(Sheet sheet, int headerRowIndex) {
        return buildHeaderMap(sheet, headerRowIndex, 256);
    }

    /**
     * 构建表头映射（默认使用第 0 行作为表头）。
     *
     * @param sheet 工作页
     * @return 映射
     */
    public static Map<String, Integer> buildHeaderMap(Sheet sheet) {
        return buildHeaderMap(sheet, 0);
    }

    /**
     * 查找表头行：从 startRow 起向下扫描指定范围，找到第一个包含任一 given 的行索引。
     *
     * <p>匹配规则：
     * <ul>
     *     <li>单元格 trim 后与 given 相等</li>
     *     <li>或 normalize 后与 given normalize 相等</li>
     * </ul>
     *
     * @param sheet 工作页
     * @param startRow 起始行索引（0-based）
     * @param scanRows 扫描的最大行数（包含起始行）
     * @param scanColumns 每行扫描的最大列数
     * @param anyOf 任意一个命中的表头名
     * @return 表头行索引
     */
    public static int findHeaderRow(Sheet sheet, int startRow, int scanRows, int scanColumns, String... anyOf) {
        if (sheet == null) {
            return startRow;
        }
        if (anyOf == null || anyOf.length == 0) {
            return startRow;
        }

        int normalizedStartRow = Math.max(0, startRow);
        int maxRow = Math.min(normalizedStartRow + Math.max(0, scanRows - 1), sheet.getLastRowNum());
        int maxCol = Math.max(0, scanColumns);

        for (int r = normalizedStartRow; r <= maxRow; r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                continue;
            }
            for (int c = 0; c < maxCol; c++) {
                Cell cell = row.getCell(c);
                if (cell == null) {
                    continue;
                }
                String value = (String) getCellValue(cell, DataType.string);
                if (value == null) {
                    continue;
                }
                String t = value.trim();
                for (String expected : anyOf) {
                    if (expected == null) {
                        continue;
                    }
                    if (t.equals(expected) || Objects.equals(normalizeHeader(t), normalizeHeader(expected))) {
                        return r;
                    }
                }
            }
        }
        return startRow;
    }

    /**
     * 查找表头行：从 startRow 起最多向下扫描 6 行、每行最多扫描 50 列。
     *
     * @param sheet 工作页
     * @param startRow 起始行索引（0-based）
     * @param anyOf 任意一个命中的表头名
     * @return 表头行索引
     */
    public static int findHeaderRow(Sheet sheet, int startRow, String... anyOf) {
        return findHeaderRow(sheet, startRow, 6, 50, anyOf);
    }

    /**
     * 从字符串解析 LocalDate，支持 yyyyMMdd、yyyy-MM-dd。
     *
     * @param s 日期字符串
     * @return LocalDate
     */
    public static LocalDate parseLocalDate(String s) {
        if (s == null || s.isEmpty()) {
            return null;
        }
        String value = s.trim();
        try {
            if (value.length() == 8 && value.matches("\\d{8}")) {
                return LocalDate.of(
                    Integer.parseInt(value.substring(0, 4)),
                    Integer.parseInt(value.substring(4, 6)),
                    Integer.parseInt(value.substring(6, 8)));
            }
            return LocalDate.parse(value);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 从键值 Map 获取对应 value，会尝试原 key 及规范化后的 key（去空格等）。
     *
     * @param kv 键值 Map
     * @param key 原始 key
     * @return value
     */
    public static String getValueByKey(Map<String, String> kv, String key) {
        if (kv == null || key == null) {
            return null;
        }
        String value = kv.get(key);
        if (value != null && !value.isEmpty()) {
            return value;
        }
        value = kv.get(normalizeHeader(key));
        if (value != null && !value.isEmpty()) {
            return value;
        }
        return null;
    }

    public static boolean isEmptyRow(Row row, Map<String, Integer> headerMap) {
        for (String headerName : headerMap.keySet()) {
            String v = getStr(row, headerMap, headerName);
            if (v != null && !v.trim().isEmpty()) return false;
        }
        return true;
    }

    /**
     * 从表头 sheet 构建「字段名 -> 值」映射。支持海关单一窗口导出格式：每行可为多对键值 (A,B)、(C,D)、(E,F)。
     *
     * @param sheet 工作页
     * @return 键值 Map（含规范化 key）
     */
    public static Map<String, String> buildKeyValueFromSheet(Sheet sheet) {
        Map<String, String> out = new LinkedHashMap<>();
        if (sheet == null) {
            return out;
        }
        int lastRowNum = sheet.getLastRowNum();
        for (int r = 0; r <= lastRowNum; r++) {
            Row row = sheet.getRow(r);
            if (row == null) continue;
            putKeyValuePair(out, row, 0, 1);
            putKeyValuePair(out, row, 2, 3);
            putKeyValuePair(out, row, 4, 5);
        }
        return out;
    }

    private static void putKeyValuePair(Map<String, String> out, Row row, int keyCol, int valueCol) {
        String key = getStrByIndex(row, keyCol);
        if (key == null || key.isBlank()) return;
        key = key.trim();
        String value = getStrByIndex(row, valueCol);
        if (value != null) value = value.trim();
        out.put(key, value);
        String norm = normalizeHeader(key);
        if (!norm.isEmpty() && !out.containsKey(norm)) out.put(norm, value);
    }

    /** 按列索引取字符串（不依赖表头） */
    public static String getStrByIndex(Row row, int columnIndex) {
        if (row == null || columnIndex < 0) return null;
        Object v = getCellValue(row.getCell(columnIndex), DataType.string);
        return v == null ? null : v.toString();
    }

    /** 按列索引取整数 */
    public static Integer getIntByIndex(Row row, int columnIndex) {
        String s = getStrByIndex(row, columnIndex);
        if (s == null || s.isEmpty()) return null;
        try {
            return new BigDecimal(s).intValue();
        } catch (Exception e) {
            return null;
        }
    }

    /** 按列索引取 BigDecimal */
    public static BigDecimal getBigDecimalByIndex(Row row, int columnIndex) {
        if (row == null || columnIndex < 0) return null;
        Cell cell = row.getCell(columnIndex);
        if (cell == null) return null;
        Object v = getCellValue(cell, DataType.decimal);
        if (v instanceof BigDecimal bd) return bd;
        String s = getStrByIndex(row, columnIndex);
        if (s == null || s.isEmpty()) return null;
        try {
            return new BigDecimal(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    /** 按表头名从行中取字符串（会尝试规范化表头名） */
    public static String getStr(Row row, Map<String, Integer> headerMap, String headerName) {
        if (row == null || headerMap == null) return null;
        Integer col = headerMap.get(headerName);
        if (col == null) col = headerMap.get(normalizeHeader(headerName));
        if (col == null) return null;
        return getStrByIndex(row, col);
    }

    /** 按多个表头名依次尝试，返回第一个非空字符串 */
    public static String getStr(Row row, Map<String, Integer> headerMap, String... headerNames) {
        for (String name : headerNames) {
            String v = getStr(row, headerMap, name);
            if (v != null && !v.isEmpty()) return v;
        }
        return null;
    }

    /** 按表头名从行中取整数 */
    public static Integer getInt(Row row, Map<String, Integer> headerMap, String headerName) {
        String s = getStr(row, headerMap, headerName);
        if (s == null || s.isEmpty()) return null;
        try {
            return new BigDecimal(s).intValue();
        } catch (Exception e) {
            return null;
        }
    }

    /** 按多个表头名依次尝试，返回第一个非空整数 */
    public static Integer getInt(Row row, Map<String, Integer> headerMap, String... headerNames) {
        String s = getStr(row, headerMap, headerNames);
        if (s == null || s.isEmpty()) return null;
        try {
            return new BigDecimal(s).intValue();
        } catch (Exception e) {
            return null;
        }
    }

    /** 按表头名从行中取 BigDecimal */
    public static BigDecimal getBigDecimal(Row row, Map<String, Integer> headerMap, String headerName) {
        if (row == null || headerMap == null) return null;
        Integer col = headerMap.get(headerName);
        if (col == null) col = headerMap.get(normalizeHeader(headerName));
        if (col == null) return null;
        return getBigDecimalByIndex(row, col);
    }

    /** 按多个表头名依次尝试，返回第一个非空 BigDecimal */
    public static BigDecimal getBigDecimal(Row row, Map<String, Integer> headerMap, String... headerNames) {
        for (String name : headerNames) {
            BigDecimal v = getBigDecimal(row, headerMap, name);
            if (v != null) return v;
        }
        return null;
    }

    public static BigDecimal parseBigDecimal(String s) {
        if (s == null || s.trim().isEmpty()) return null;
        try {
            return new BigDecimal(s.trim());
        } catch (Exception e) {
            return null;
        }
    }

    public static String str(Row row, Map<String, Integer> headerMap, int fallbackCol, String... headerNames) {
        String v = getStr(row, headerMap, headerNames);
        if (v != null && !v.isEmpty()) return v;
        return getStrByIndex(row, fallbackCol);
    }

    public static Integer intVal(Row row, Map<String, Integer> headerMap, int fallbackCol, String... headerNames) {
        Integer v = getInt(row, headerMap, headerNames);
        if (v != null) return v;
        return getIntByIndex(row, fallbackCol);
    }

    public static BigDecimal dec(Row row, Map<String, Integer> headerMap, int fallbackCol, String... headerNames) {
        BigDecimal v = getBigDecimal(row, headerMap, headerNames);
        if (v != null) return v;
        return getBigDecimalByIndex(row, fallbackCol);
    }

    public static Sheet getSheetByName(Workbook workbook, String name) {
        if (name == null) return null;
        for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
            Sheet s = workbook.getSheetAt(i);
            if (s != null && name.equals(s.getSheetName())) return s;
        }
        return null;
    }

    /**
     * 列名转换为列索引（0-based）。
     *
     * @param columnName 列名，如 A、AA
     * @return 0-based 列索引
     */
    public static int cellToIndex(String columnName) {
        return CellReference.convertColStringToIndex(Objects.requireNonNull(columnName).trim().toUpperCase(Locale.ROOT));
    }

    /**
     * 列索引（0-based）转换为列名（A、AA）。
     *
     * @param columnIndex 0-based 列索引
     * @return 列名
     */
    public static String indexToCell(int columnIndex) {
        if (columnIndex < 0) {
            throw new IllegalArgumentException("columnIndex 必须 >= 0");
        }
        return CellReference.convertNumToColString(columnIndex);
    }

    /**
     * A1 风格坐标解析为行列索引（0-based）。
     *
     * <p>支持 A1 / AA10；也会容忍 A0（按第 1 行处理）。</p>
     *
     * @param cellName 坐标
     * @return 行列索引
     */
    public static CellPos cellNameToIndex(String cellName) {
        String trimmed = Objects.requireNonNull(cellName).trim();
        Matcher matcher = A1_PATTERN.matcher(trimmed);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("无法解析单元格坐标: " + cellName);
        }
        int columnIndex = cellToIndex(matcher.group(1));
        int row1Based = Integer.parseInt(matcher.group(2));
        int rowIndex = Math.max(0, row1Based - 1);
        return new CellPos(rowIndex, columnIndex);
    }

    /**
     * 列偏移（只改变列，不改变行）。
     *
     * @param cellName A1 坐标
     * @param addColumn 增加的列数，可为负
     * @return 新坐标
     */
    public static String addCell(String cellName, int addColumn) {
        CellPos pos = cellNameToIndex(cellName);
        int newColumnIndex = pos.columnIndex + addColumn;
        if (newColumnIndex < 0) {
            throw new IllegalArgumentException("列偏移后小于 0: " + newColumnIndex);
        }
        return indexToCell(newColumnIndex) + (pos.rowIndex + 1);
    }

    /**
     * 创建字体。
     *
     * @param workbook 工作簿
     * @param bold 是否粗体
     * @param fontName 字体名
     * @param size 字号
     * @param italic 是否斜体
     * @param color 字体颜色
     * @param underline 是否下划线
     * @return 字体对象
     */
    public static Font makeFont(Workbook workbook, boolean bold, String fontName, int size, boolean italic, IndexedColors color, boolean underline) {
        Font font = workbook.createFont();
        font.setBold(bold);
        font.setFontName(fontName);
        font.setFontHeightInPoints((short) size);
        font.setItalic(italic);
        if (color != null) {
            font.setColor(color.getIndex());
        }
        if (underline) {
            font.setUnderline(Font.U_SINGLE);
        }
        return font;
    }

    /**
     * 创建字体（常用简化版本）。
     *
     * @param workbook 工作簿
     * @param bold 是否粗体
     * @param fontName 字体名
     * @param size 字号
     * @return 字体对象
     */
    public static Font makeFont(Workbook workbook, boolean bold, String fontName, int size) {
        return makeFont(workbook, bold, fontName, size, false, IndexedColors.BLACK, false);
    }

    /**
     * 创建单元格样式。
     *
     * @param workbook 工作簿
     * @param horizontal 水平对齐
     * @param vertical 垂直对齐
     * @param wrapText 是否自动换行
     * @return 样式
     */
    public static CellStyle makeCellStyle(Workbook workbook, HorizontalAlignment horizontal, VerticalAlignment vertical, boolean wrapText) {
        return makeCellStyle(workbook, horizontal, vertical, wrapText, null);
    }

    /**
     * 创建单元格样式（支持指定字体）。
     *
     * @param workbook 工作簿
     * @param horizontal 水平对齐
     * @param vertical 垂直对齐
     * @param wrapText 是否自动换行
     * @param font 字体，可为 null
     * @return 样式
     */
    public static CellStyle makeCellStyle(Workbook workbook, HorizontalAlignment horizontal, VerticalAlignment vertical, boolean wrapText, Font font) {
        CellStyle style = workbook.createCellStyle();
        if (horizontal != null) {
            style.setAlignment(horizontal);
        }
        if (vertical != null) {
            style.setVerticalAlignment(vertical);
        }
        style.setWrapText(wrapText);
        if (font != null) {
            style.setFont(font);
        }
        return style;
    }

    /**
     * 合并单元格（按索引）。
     *
     * @param sheet 工作页
     * @param startRow 起始行（0-based）
     * @param startCell 起始列（0-based）
     * @param endRow 结束行（0-based）
     * @param endCell 结束列（0-based）
     * @return 合并区域
     */
    public static CellRangeAddress mergeCell(Sheet sheet, int startRow, int startCell, int endRow, int endCell) {
        CellRangeAddress range = new CellRangeAddress(startRow, endRow, startCell, endCell);
        sheet.addMergedRegion(range);
        return range;
    }

    /**
     * 合并单元格（A1 坐标）。
     *
     * @param sheet 工作页
     * @param start 起始坐标（A1）
     * @param end 结束坐标（A1）
     * @return 合并区域
     */
    public static CellRangeAddress mergeCell(Sheet sheet, String start, String end) {
        CellPos startPos = cellNameToIndex(start);
        CellPos endPos = cellNameToIndex(end);
        return mergeCell(sheet, startPos.rowIndex, startPos.columnIndex, endPos.rowIndex, endPos.columnIndex);
    }

    /**
     * 创建或获取单元格（按索引）。
     *
     * @param sheet 工作页
     * @param rowIndex 行索引（0-based）
     * @param columnIndex 列索引（0-based）
     * @param style 样式，可为 null
     * @return 单元格
     */
    public static Cell makeCell(Sheet sheet, int rowIndex, int columnIndex, CellStyle style) {
        Row row = sheet.getRow(rowIndex);
        if (row == null) {
            row = sheet.createRow(rowIndex);
        }
        Cell cell = row.getCell(columnIndex);
        if (cell == null) {
            cell = row.createCell(columnIndex);
        }
        if (style != null) {
            cell.setCellStyle(style);
        }
        return cell;
    }

    /**
     * 创建或获取单元格（按索引）。
     *
     * @param sheet 工作页
     * @param rowIndex 行索引（0-based）
     * @param columnIndex 列索引（0-based）
     * @return 单元格
     */
    public static Cell makeCell(Sheet sheet, int rowIndex, int columnIndex) {
        return makeCell(sheet, rowIndex, columnIndex, null);
    }

    /**
     * 创建或获取单元格（A1 坐标）。
     *
     * @param sheet 工作页
     * @param cellName A1 坐标
     * @return 单元格
     */
    public static Cell makeCell(Sheet sheet, String cellName) {
        CellPos pos = cellNameToIndex(cellName);
        return makeCell(sheet, pos.rowIndex, pos.columnIndex);
    }

    /**
     * 创建或获取单元格（A1 坐标）并设置样式。
     *
     * @param sheet 工作页
     * @param cellName A1 坐标
     * @param style 样式
     * @return 单元格
     */
    public static Cell makeCell(Sheet sheet, String cellName, CellStyle style) {
        CellPos pos = cellNameToIndex(cellName);
        return makeCell(sheet, pos.rowIndex, pos.columnIndex, style);
    }

    /**
     * 写入单元格（按范围）。如范围大于 1 个单元格，则自动合并。
     *
     * <p>写入规则：
     * <ul>
     *     <li>String 且以 '=' 开头：写入公式（去掉 '='）。</li>
     *     <li>LocalDate / LocalDateTime：直接写入，POI 会按日期处理。</li>
     *     <li>BigDecimal / Number：写入为数值（double）。</li>
     *     <li>其它对象：写入 {@code toString()}。</li>
     * </ul>
     *
     * @param sheet 工作页
     * @param startRow 起始行（0-based）
     * @param startCell 起始列（0-based）
     * @param endRow 结束行（0-based）
     * @param endCell 结束列（0-based）
     * @param value 写入值
     * @param style 样式，可为 null
     * @return 写入的左上角单元格
     */
    public static Cell writeToCell(Sheet sheet, int startRow, int startCell, int endRow, int endCell, Object value, CellStyle style) {
        int normalizedStartRow = Math.min(startRow, endRow);
        int normalizedEndRow = Math.max(startRow, endRow);
        int normalizedStartCell = Math.min(startCell, endCell);
        int normalizedEndCell = Math.max(startCell, endCell);

        Cell cell = makeCell(sheet, normalizedStartRow, normalizedStartCell);
        if (style != null) {
            applyStyleToRegion(sheet, normalizedStartRow, normalizedStartCell, normalizedEndRow, normalizedEndCell, style);
            adjustRowHeightByFont(cell);
        }

        writeValue(cell, value);

        boolean needMerge = normalizedStartRow != normalizedEndRow || normalizedStartCell != normalizedEndCell;
        if (needMerge) {
            mergeCell(sheet, normalizedStartRow, normalizedStartCell, normalizedEndRow, normalizedEndCell);
        }
        return cell;
    }

    /**
     * 写入单个单元格（按索引）。
     *
     * @param sheet 工作页
     * @param rowIndex 行索引（0-based）
     * @param columnIndex 列索引（0-based）
     * @param value 写入值
     * @param style 样式，可为 null
     * @return 单元格
     */
    public static Cell writeToCell(Sheet sheet, int rowIndex, int columnIndex, Object value, CellStyle style) {
        return writeToCell(sheet, rowIndex, columnIndex, rowIndex, columnIndex, value, style);
    }

    /**
     * 写入单元格（A1 坐标，支持范围）。
     *
     * @param sheet 工作页
     * @param startCell 起始坐标（A1）
     * @param endCell 结束坐标（A1）
     * @param value 写入值
     * @param style 样式，可为 null
     * @return 左上角单元格
     */
    public static Cell writeToCell(Sheet sheet, String startCell, String endCell, Object value, CellStyle style) {
        CellPos startPos = cellNameToIndex(startCell);
        CellPos endPos = cellNameToIndex(endCell);
        return writeToCell(sheet, startPos.rowIndex, startPos.columnIndex, endPos.rowIndex, endPos.columnIndex, value, style);
    }

    /**
     * 写入单元格（A1 坐标）。
     *
     * @param sheet 工作页
     * @param cellName 坐标（A1）
     * @param value 写入值
     * @param style 样式，可为 null
     * @return 单元格
     */
    public static Cell writeToCell(Sheet sheet, String cellName, Object value, CellStyle style) {
        CellPos pos = cellNameToIndex(cellName);
        return writeToCell(sheet, pos.rowIndex, pos.columnIndex, value, style);
    }

    /**
     * 给工作页所有已有单元格补齐边框，并为合并单元格补齐区域边框。
     *
     * <p>说明：POI 的 CellStyle 可能被多个单元格共享，直接修改会影响其它单元格。
     * 因此这里会基于原样式克隆后再设置边框，并在同一个工作簿内做简单缓存复用。</p>
     *
     * @param sheet 工作页
     * @param border 边框样式
     * @param color 边框颜色
     */
    public static void fillAllBorder(Sheet sheet, BorderStyle border, IndexedColors color) {
        Map<Integer, CellStyle> styleCache = new HashMap<>();

        for (Row row : sheet) {
            for (Cell cell : row) {
                CellStyle bordered = toBorderedStyle(sheet.getWorkbook(), cell.getCellStyle(), border, color, styleCache);
                cell.setCellStyle(bordered);
            }
        }

        for (CellRangeAddress mergedRegion : sheet.getMergedRegions()) {
            fillRegionBorder(sheet, mergedRegion, border, color);
        }
    }

    /**
     * 给合并区域增加边框（区域边框）。
     *
     * @param sheet 工作页
     * @param mergedRegion 合并区域
     * @param border 边框样式
     * @param color 边框颜色
     */
    public static void fillRegionBorder(Sheet sheet, CellRangeAddress mergedRegion, BorderStyle border, IndexedColors color) {
        RegionUtil.setBorderTop(border, mergedRegion, sheet);
        RegionUtil.setBorderBottom(border, mergedRegion, sheet);
        RegionUtil.setBorderLeft(border, mergedRegion, sheet);
        RegionUtil.setBorderRight(border, mergedRegion, sheet);

        if (color != null) {
            RegionUtil.setBottomBorderColor(color.getIndex(), mergedRegion, sheet);
            RegionUtil.setLeftBorderColor(color.getIndex(), mergedRegion, sheet);
            RegionUtil.setRightBorderColor(color.getIndex(), mergedRegion, sheet);
            RegionUtil.setTopBorderColor(color.getIndex(), mergedRegion, sheet);
        }
    }

    /**
     * 获取单元格值（字符串）。
     *
     * @param sheet 工作页
     * @param rowIndex 行索引（0-based）
     * @param cellIndex 列索引（0-based）
     * @return 字符串值
     */
    public static String getCellValueAsString(Sheet sheet, int rowIndex, int cellIndex) {
        return (String) getCellValue(sheet, rowIndex, cellIndex, DataType.string);
    }

    /**
     * 获取单元格值（BigDecimal）。
     *
     * @param sheet 工作页
     * @param rowIndex 行索引（0-based）
     * @param cellIndex 列索引（0-based）
     * @return BigDecimal 值
     */
    public static BigDecimal getCellValueAsBigDecimal(Sheet sheet, int rowIndex, int cellIndex) {
        return (BigDecimal) getCellValue(sheet, rowIndex, cellIndex, DataType.decimal);
    }

    /**
     * 获取单元格值（整数）。
     *
     * @param sheet 工作页
     * @param rowIndex 行索引（0-based）
     * @param cellIndex 列索引（0-based）
     * @return 整数值
     */
    public static Integer getCellValueAsInteger(Sheet sheet, int rowIndex, int cellIndex) {
        BigDecimal val = getCellValueAsBigDecimal(sheet, rowIndex, cellIndex);
        return val != null ? val.intValue() : null;
    }

    /**
     * 获取单元格值（会自动处理合并单元格：若坐标位于合并区域内，会取合并区域左上角）。
     *
     * @param sheet 工作页
     * @param rowIndex 行索引（0-based）
     * @param cellIndex 列索引（0-based）
     * @param dataType 数据类型
     * @return 值（根据 dataType 返回不同类型）
     */
    public static Object getCellValue(Sheet sheet, int rowIndex, int cellIndex, DataType dataType) {
        CellRangeAddress mergedRegion = findMergedRegion(sheet, rowIndex, cellIndex);
        int valueRowIndex = mergedRegion == null ? rowIndex : mergedRegion.getFirstRow();
        int valueCellIndex = mergedRegion == null ? cellIndex : mergedRegion.getFirstColumn();

        Row row = sheet.getRow(valueRowIndex);
        if (row == null) {
            return defaultValue(dataType);
        }
        Cell cell = row.getCell(valueCellIndex);
        return getCellValue(cell, dataType);
    }

    /**
     * 获取单元格值（不计算公式）。
     *
     * @param cell 单元格
     * @param dataType 目标类型
     * @return 值
     */
    public static Object getCellValue(Cell cell, DataType dataType) {
        return getCellValue(cell, dataType, null);
    }

    /**
     * 获取单元格值（可选计算公式）。
     *
     * @param cell 单元格
     * @param dataType 目标类型
     * @param evaluator 公式计算器，可为 null
     * @return 值
     */
    public static Object getCellValue(Cell cell, DataType dataType, FormulaEvaluator evaluator) {
        try {
            if (cell == null) {
                return defaultValue(dataType);
            }

            if (dataType == DataType.formula) {
                if (evaluator == null) {
                    return cell.getCellType() == CellType.FORMULA ? cell.getCellFormula() : getCellValue(cell, DataType.string);
                }
                return evaluateCellValue(cell, evaluator);
            }

            CellType cellType = cell.getCellType();
            if (cellType == CellType.FORMULA && evaluator != null) {
                return convertCellValue(evaluateCellValue(cell, evaluator), dataType);
            }

            if (dataType == DataType.date) {
                return toLocalDate(cell);
            }
            if (dataType == DataType.decimal) {
                return toBigDecimal(cell);
            }
            return toStringValue(cell);
        } catch (Exception e) {
            throw new IllegalStateException(String.format("无法解析单元格的值[%s],行:%d,列:%d", cell, safeRowIndex(cell), safeColumnIndex(cell)), e);
        }
    }

    /**
     * 获取单元格值（A1 坐标）。
     *
     * @param sheet 工作页
     * @param cellName 单元格坐标（A1）
     * @param dataType 目标类型
     * @return 值
     */
    public static Object getCellValue(Sheet sheet, String cellName, DataType dataType) {
        CellPos pos = cellNameToIndex(cellName);
        return getCellValue(sheet, pos.rowIndex, pos.columnIndex, dataType);
    }

    /**
     * 根据给定的“依据列”合并“目标列”。
     *
     * <p>示例：依据 A、B 两列值相同的连续行，将 C、D 列合并。</p>
     *
     * @param sheet 工作页
     * @param startRow 起始行（0-based，包含）
     * @param endRow 结束行（0-based，包含），不限制传 -1
     * @param according 依据列（列名，如 A、B）
     * @param operation 需要合并的列（列名，如 C、D）
     */
    public static void mergeByCellEquals(Sheet sheet, int startRow, int endRow, String[] according, String[] operation) {
        if (according == null || according.length == 0) {
            return;
        }
        if (operation == null || operation.length == 0) {
            return;
        }

        int lastRowNum = sheet.getLastRowNum();
        int normalizedStartRow = Math.max(0, startRow);
        int normalizedEndRow = endRow >= 0 ? Math.min(lastRowNum, endRow) : lastRowNum;
        if (normalizedStartRow > normalizedEndRow) {
            return;
        }

        List<int[]> merges = new ArrayList<>();

        int mergeStartRow = normalizedStartRow;
        List<String> startRowValues = rowValues(sheet, normalizedStartRow, according);

        for (int rowIdx = normalizedStartRow + 1; rowIdx <= normalizedEndRow; rowIdx++) {
            List<String> currentRowValues = rowValues(sheet, rowIdx, according);
            if (!Objects.equals(startRowValues, currentRowValues)) {
                int mergeEndRow = rowIdx - 1;
                if (mergeEndRow - mergeStartRow > 0) {
                    merges.add(new int[]{mergeStartRow, mergeEndRow});
                }
                startRowValues = currentRowValues;
                mergeStartRow = rowIdx;
                continue;
            }

            if (rowIdx == normalizedEndRow) {
                int mergeEndRow = rowIdx;
                if (mergeEndRow - mergeStartRow > 0) {
                    merges.add(new int[]{mergeStartRow, mergeEndRow});
                }
            }
        }

        for (int[] merge : merges) {
            for (String columnName : operation) {
                int colIndex = cellToIndex(columnName);
                CellRangeAddress rangeAddress = mergeCell(sheet, merge[0], colIndex, merge[1], colIndex);
                Cell cell = SheetUtil.getCell(sheet, rangeAddress.getFirstRow(), rangeAddress.getFirstColumn());
                if (cell != null && cell.getCellStyle() != null) {
                    cell.getCellStyle().setVerticalAlignment(VerticalAlignment.CENTER);
                }
            }
        }
    }

    /**
     * 根据给定的“依据列”合并“目标列”（全表范围）。
     *
     * @param sheet 工作页
     * @param according 依据列（列名，如 A、B）
     * @param operation 需要合并的列（列名，如 C、D）
     */
    public static void mergeByCellEquals(Sheet sheet, String[] according, String[] operation) {
        mergeByCellEquals(sheet, 0, -1, according, operation);
    }

    /**
     * 自动调整列宽（对指定列）。
     *
     * <p>注意：对大量数据表格可能较慢。</p>
     *
     * @param sheet 工作页
     * @param fromColumnIndex 起始列（0-based，包含）
     * @param toColumnIndex 结束列（0-based，包含）
     */
    public static void autoSizeColumns(Sheet sheet, int fromColumnIndex, int toColumnIndex) {
        int start = Math.max(0, fromColumnIndex);
        int end = Math.max(start, toColumnIndex);
        for (int i = start; i <= end; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private static void writeValue(Cell cell, Object value) {
        if (value == null) {
            cell.setBlank();
            return;
        }

        if (value instanceof String stringValue) {
            if (stringValue.startsWith("=")) {
                cell.setCellFormula(stringValue.substring(1));
            } else {
                cell.setCellValue(stringValue);
            }
            return;
        }
        if (value instanceof Date date) {
            cell.setCellValue(date);
            return;
        }
        if (value instanceof Boolean booleanValue) {
            cell.setCellValue(booleanValue);
            return;
        }
        if (value instanceof Calendar calendar) {
            cell.setCellValue(calendar);
            return;
        }
        if (value instanceof LocalDate localDate) {
            cell.setCellValue(localDate);
            return;
        }
        if (value instanceof LocalDateTime localDateTime) {
            cell.setCellValue(localDateTime);
            return;
        }
        if (value instanceof RichTextString richTextString) {
            cell.setCellValue(richTextString);
            return;
        }
        if (value instanceof BigDecimal decimal) {
            cell.setCellValue(decimal.doubleValue());
            return;
        }
        if (value instanceof Number number) {
            cell.setCellValue(number.doubleValue());
            return;
        }
        cell.setCellValue(value.toString());
    }

    private static void adjustRowHeightByFont(Cell cell) {
        CellStyle cellStyle = cell.getCellStyle();
        if (cellStyle == null) {
            return;
        }
        Workbook workbook = cell.getSheet().getWorkbook();
        Font font = workbook.getFontAt(cellStyle.getFontIndexAsInt());
        int fontHeight = font.getFontHeightInPoints();
        if (cell.getRow().getHeightInPoints() < fontHeight) {
            cell.getRow().setHeightInPoints(fontHeight);
        }
    }

    private static void applyStyleToRegion(Sheet sheet, int startRow, int startCol, int endRow, int endCol, CellStyle style) {
        for (int r = startRow; r <= endRow; r++) {
            for (int c = startCol; c <= endCol; c++) {
                makeCell(sheet, r, c, style);
            }
        }
    }

    private static CellRangeAddress findMergedRegion(Sheet sheet, int rowIndex, int columnIndex) {
        for (CellRangeAddress region : sheet.getMergedRegions()) {
            if (region.isInRange(rowIndex, columnIndex)) {
                return region;
            }
        }
        return null;
    }

    private static Object defaultValue(DataType dataType) {
        return switch (dataType) {
            case date, string -> null;
            case decimal, formula -> null;
        };
    }

    private static String toStringValue(Cell cell) {
        CellType cellType = cell.getCellType();
        if (cellType == CellType.STRING) {
            return cell.getStringCellValue();
        }
        if (cellType == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
        }
        if (cellType == CellType.BOOLEAN) {
            return cell.getBooleanCellValue() ? "true" : "false";
        }
        if (cellType == CellType.FORMULA) {
            return cell.getCellFormula();
        }
        return null;
    }

    private static BigDecimal toBigDecimal(Cell cell) {
        CellType cellType = cell.getCellType();
        if (cellType == CellType.NUMERIC) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        if (cellType == CellType.STRING) {
            String str = cell.getStringCellValue();
            if (str == null || str.isBlank()) {
                return null;
            }
            return new BigDecimal(str.trim());
        }
        if (cellType == CellType.BOOLEAN) {
            return cell.getBooleanCellValue() ? BigDecimal.ONE : BigDecimal.ZERO;
        }
        if (cellType == CellType.FORMULA) {
            return BigDecimal.valueOf(cell.getNumericCellValue());
        }
        return null;
    }

    private static LocalDate toLocalDate(Cell cell) {
        if (cell.getCellType() == CellType.BLANK) {
            return null;
        }
        if (cell.getCellType() == CellType.STRING) {
            String str = cell.getStringCellValue();
            if (str == null || str.isBlank()) {
                return null;
            }
            return LocalDate.parse(str.trim());
        }
        if (cell.getCellType() == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            Date date = cell.getDateCellValue();
            if (date == null) {
                return null;
            }
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        if (cell.getCellType() == CellType.FORMULA && DateUtil.isCellDateFormatted(cell)) {
            Date date = cell.getDateCellValue();
            if (date == null) {
                return null;
            }
            return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        }
        return null;
    }

    private static Object evaluateCellValue(Cell cell, FormulaEvaluator evaluator) {
        CellValue cellValue = evaluator.evaluate(cell);
        if (cellValue == null) {
            return null;
        }
        return switch (cellValue.getCellType()) {
            case STRING -> cellValue.getStringValue();
            case NUMERIC -> BigDecimal.valueOf(cellValue.getNumberValue());
            case BOOLEAN -> cellValue.getBooleanValue();
            case BLANK -> null;
            case ERROR -> null;
            case FORMULA, _NONE -> null;
        };
    }

    private static Object convertCellValue(Object value, DataType dataType) {
        if (value == null) {
            return null;
        }
        if (dataType == DataType.string) {
            return String.valueOf(value);
        }
        if (dataType == DataType.decimal) {
            if (value instanceof BigDecimal bigDecimal) {
                return bigDecimal;
            }
            if (value instanceof Number number) {
                return BigDecimal.valueOf(number.doubleValue());
            }
            return new BigDecimal(String.valueOf(value));
        }
        if (dataType == DataType.date) {
            if (value instanceof LocalDate localDate) {
                return localDate;
            }
            if (value instanceof Date date) {
                return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            }
            return null;
        }
        return value;
    }

    private static List<String> rowValues(Sheet sheet, int rowIndex, String[] accordingColumns) {
        List<String> values = new ArrayList<>(accordingColumns.length);
        for (String columnName : accordingColumns) {
            int colIndex = cellToIndex(columnName);
            Object cellValue = getCellValue(sheet, rowIndex, colIndex, DataType.string);
            values.add(cellValue == null ? null : String.valueOf(cellValue));
        }
        return values;
    }

    private static CellStyle toBorderedStyle(Workbook workbook, CellStyle baseStyle, BorderStyle border, IndexedColors color, Map<Integer, CellStyle> cache) {
        short baseStyleIndex = baseStyle == null ? -1 : baseStyle.getIndex();
        int key = Objects.hash(baseStyleIndex, border, color == null ? -1 : color.getIndex());
        CellStyle cached = cache.get(key);
        if (cached != null) {
            return cached;
        }

        CellStyle style = workbook.createCellStyle();
        if (baseStyle != null) {
            style.cloneStyleFrom(baseStyle);
        }

        style.setBorderBottom(border);
        style.setBorderLeft(border);
        style.setBorderRight(border);
        style.setBorderTop(border);

        if (color != null) {
            style.setBottomBorderColor(color.getIndex());
            style.setLeftBorderColor(color.getIndex());
            style.setRightBorderColor(color.getIndex());
            style.setTopBorderColor(color.getIndex());
        }

        cache.put(key, style);
        return style;
    }

    private static int safeRowIndex(Cell cell) {
        return cell == null ? -1 : cell.getRowIndex();
    }

    private static int safeColumnIndex(Cell cell) {
        return cell == null ? -1 : cell.getColumnIndex();
    }

    /**
     * 单元格位置（行列索引均为 0-based）。
     *
     * @param rowIndex 行索引
     * @param columnIndex 列索引
     */
    public record CellPos(int rowIndex, int columnIndex) {
    }
}

