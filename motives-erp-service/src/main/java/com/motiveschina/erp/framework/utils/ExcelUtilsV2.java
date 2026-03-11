package com.motiveschina.erp.framework.utils;

import lombok.experimental.UtilityClass;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.FileMagic;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.CellReference;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class ExcelUtilsV2 {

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
     * 在工作页内按“单元格文本值”查找第一个匹配单元格（全表扫描）。
     *
     * @param sheet 工作页
     * @param flag  需要匹配的文本
     * @return 找到返回单元格，否则返回 null
     */
    public static Cell findCell(Sheet sheet, String flag) {
        for (Row row : sheet) {
            for (Cell cell : row) {
                String value = (String) getCellValue(cell, ExcelUtilsV2.DataType.string);
                if (Objects.equals(flag, value)) {
                    return cell;
                }
            }
        }
        return null;
    }

    /**
     * 获取单元格值（字符串）。
     *
     * @param sheet     工作页
     * @param rowIndex  行索引（0-based）
     * @param cellIndex 列索引（0-based）
     * @return 字符串值
     */
    public static String getCellValueAsString(Sheet sheet, int rowIndex, int cellIndex) {
        return (String) getCellValue(sheet, rowIndex, cellIndex, ExcelUtilsV2.DataType.string);
    }

    /**
     * 获取单元格值（BigDecimal）。
     *
     * @param sheet     工作页
     * @param rowIndex  行索引（0-based）
     * @param cellIndex 列索引（0-based）
     * @return BigDecimal 值
     */
    public static BigDecimal getCellValueAsBigDecimal(Sheet sheet, int rowIndex, int cellIndex) {
        return (BigDecimal) getCellValue(sheet, rowIndex, cellIndex, ExcelUtilsV2.DataType.decimal);
    }

    /**
     * 获取单元格值（整数）。
     *
     * @param sheet     工作页
     * @param rowIndex  行索引（0-based）
     * @param cellIndex 列索引（0-based）
     * @return 整数值
     */
    public static Integer getCellValueAsInteger(Sheet sheet, int rowIndex, int cellIndex) {
        BigDecimal val = getCellValueAsBigDecimal(sheet, rowIndex, cellIndex);
        return val != null ? val.intValue() : null;
    }

    /**
     * 获取单元格值（不计算公式）。
     *
     * @param cell     单元格
     * @param dataType 目标类型
     * @return 值
     */
    public static Object getCellValue(Cell cell, ExcelUtilsV2.DataType dataType) {
        return getCellValue(cell, dataType, null);
    }

    /**
     * 获取单元格值（可选计算公式）。
     *
     * @param cell      单元格
     * @param dataType  目标类型
     * @param evaluator 公式计算器，可为 null
     * @return 值
     */
    public static Object getCellValue(Cell cell, ExcelUtilsV2.DataType dataType, FormulaEvaluator evaluator) {
        try {
            if (cell == null) {
                return defaultValue(dataType);
            }

            if (dataType == ExcelUtilsV2.DataType.formula) {
                if (evaluator == null) {
                    return cell.getCellType() == CellType.FORMULA ? cell.getCellFormula() : getCellValue(cell, ExcelUtilsV2.DataType.string);
                }
                return evaluateCellValue(cell, evaluator);
            }

            CellType cellType = cell.getCellType();
            if (cellType == CellType.FORMULA && evaluator != null) {
                return convertCellValue(evaluateCellValue(cell, evaluator), dataType);
            }

            if (dataType == ExcelUtilsV2.DataType.date) {
                return toLocalDate(cell);
            }
            if (dataType == ExcelUtilsV2.DataType.decimal) {
                return toBigDecimal(cell);
            }
            return toStringValue(cell);
        } catch (Exception e) {
            throw new IllegalStateException(String.format("无法解析单元格的值[%s],行:%d,列:%d", cell, safeRowIndex(cell), safeColumnIndex(cell)), e);
        }
    }

    /**
     * 获取单元格值（会自动处理合并单元格：若坐标位于合并区域内，会取合并区域左上角）。
     *
     * @param sheet     工作页
     * @param rowIndex  行索引（0-based）
     * @param cellIndex 列索引（0-based）
     * @param dataType  数据类型
     * @return 值（根据 dataType 返回不同类型）
     */
    public static Object getCellValue(Sheet sheet, int rowIndex, int cellIndex, ExcelUtilsV2.DataType dataType) {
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

    private static CellRangeAddress findMergedRegion(Sheet sheet, int rowIndex, int columnIndex) {
        for (CellRangeAddress region : sheet.getMergedRegions()) {
            if (region.isInRange(rowIndex, columnIndex)) {
                return region;
            }
        }
        return null;
    }

    private static Object defaultValue(ExcelUtilsV2.DataType dataType) {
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

    private static Object convertCellValue(Object value, ExcelUtilsV2.DataType dataType) {
        if (value == null) {
            return null;
        }
        if (dataType == ExcelUtilsV2.DataType.string) {
            return String.valueOf(value);
        }
        if (dataType == ExcelUtilsV2.DataType.decimal) {
            if (value instanceof BigDecimal bigDecimal) {
                return bigDecimal;
            }
            if (value instanceof Number number) {
                return BigDecimal.valueOf(number.doubleValue());
            }
            return new BigDecimal(String.valueOf(value));
        }
        if (dataType == ExcelUtilsV2.DataType.date) {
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

    private static int safeRowIndex(Cell cell) {
        return cell == null ? -1 : cell.getRowIndex();
    }

    private static int safeColumnIndex(Cell cell) {
        return cell == null ? -1 : cell.getColumnIndex();
    }


    /**
     * 读取一个区域为“行列表”，默认只在合并单元格的左上角放值，其它位置跳过。
     *
     * @param sheet     工作页
     * @param startCell A1 风格开始坐标
     * @param endCell   A1 风格结束坐标（包含）
     * @return 行列表
     */
    public static List<List<String>> toRows(Sheet sheet, String startCell, String endCell) {
        ExcelUtilsV2.CellPos start = cellNameToIndex(startCell);
        ExcelUtilsV2.CellPos end = cellNameToIndex(endCell);
        return toRows(sheet, start.rowIndex, start.columnIndex, end.rowIndex, end.columnIndex, true);
    }

    /**
     * 读取一个区域为“行列表”。
     *
     * @param sheet             工作页
     * @param startRow          起始行（0-based，包含）
     * @param startCell         起始列（0-based，包含）
     * @param endRow            结束行（0-based，包含）
     * @param endCell           结束列（0-based，包含）
     * @param mergedTopLeftOnly 合并单元格是否只保留左上角
     * @return 行列表
     */
    public static List<List<String>> toRows(Sheet sheet, int startRow, int startCell, int endRow, int endCell, boolean mergedTopLeftOnly) {
        int normalizedStartRow = Math.max(0, startRow);
        int normalizedStartCell = Math.max(0, startCell);
        int normalizedEndRow = Math.max(normalizedStartRow, endRow);
        int normalizedEndCell = Math.max(normalizedStartCell, endCell);

        List<CellRangeAddress> mergedRegions = sheet.getMergedRegions();
        List<List<String>> table = new ArrayList<>();
        for (int rowIndex = normalizedStartRow; rowIndex <= normalizedEndRow; rowIndex++) {
            List<String> row = new ArrayList<>(normalizedEndCell - normalizedStartCell + 1);
            for (int colIndex = normalizedStartCell; colIndex <= normalizedEndCell; colIndex++) {
                CellRangeAddress mergedRegion = null;
                for (CellRangeAddress region : mergedRegions) {
                    if (region.isInRange(rowIndex, colIndex)) {
                        mergedRegion = region;
                        break;
                    }
                }
                if (mergedRegion == null) {
                    row.add((String) getCellValue(sheet, rowIndex, colIndex, ExcelUtilsV2.DataType.string));
                    continue;
                }

                if (!mergedTopLeftOnly) {
                    row.add((String) getCellValue(sheet, mergedRegion.getFirstRow(), mergedRegion.getFirstColumn(), ExcelUtilsV2.DataType.string));
                    continue;
                }

                int anchorRow = Math.max(normalizedStartRow, mergedRegion.getFirstRow());
                int anchorCol = Math.max(normalizedStartCell, mergedRegion.getFirstColumn());
                if (mergedRegion.isInRange(anchorRow, anchorCol)
                    && anchorRow <= normalizedEndRow
                    && anchorCol <= normalizedEndCell
                    && rowIndex == anchorRow
                    && colIndex == anchorCol) {
                    row.add((String) getCellValue(sheet, mergedRegion.getFirstRow(), mergedRegion.getFirstColumn(), ExcelUtilsV2.DataType.string));
                }
                colIndex = Math.min(normalizedEndCell, mergedRegion.getLastColumn());
            }

            if (row.stream().anyMatch(Objects::nonNull))
                table.add(row);
        }
        return table;
    }


    /**
     * A1 风格坐标解析为行列索引（0-based）。
     *
     * <p>支持 A1 / AA10；也会容忍 A0（按第 1 行处理）。</p>
     *
     * @param cellName 坐标
     * @return 行列索引
     */
    public static ExcelUtilsV2.CellPos cellNameToIndex(String cellName) {
        String trimmed = Objects.requireNonNull(cellName).trim();
        Matcher matcher = A1_PATTERN.matcher(trimmed);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("无法解析单元格坐标: " + cellName);
        }
        int columnIndex = cellToIndex(matcher.group(1));
        int row1Based = Integer.parseInt(matcher.group(2));
        int rowIndex = Math.max(0, row1Based - 1);
        return new ExcelUtilsV2.CellPos(rowIndex, columnIndex);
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

    private static final Pattern A1_PATTERN = Pattern.compile("(?i)^\\s*([A-Z]+)\\s*(\\d+)\\s*$");


    /**
     * 单元格位置（行列索引均为 0-based）。
     *
     * @param rowIndex    行索引
     * @param columnIndex 列索引
     */
    public record CellPos(int rowIndex, int columnIndex) {
    }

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
}

