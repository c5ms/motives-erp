package com.motiveschina.erp.framework.utils;//package com.motiveschina.erp.framework.utils;
//
//import org.apache.commons.io.IOUtils;
//import org.apache.poi.hssf.usermodel.HSSFWorkbook;
//import org.apache.poi.hssf.util.HSSFColor;
//import org.apache.poi.poifs.filesystem.FileMagic;
//import org.apache.poi.ss.usermodel.*;
//import org.apache.poi.ss.util.CellRangeAddress;
//import org.apache.poi.ss.util.RegionUtil;
//import org.apache.poi.ss.util.SheetUtil;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
//import org.apache.xmlbeans.impl.common.IOUtil;
//
//import javax.annotation.Nullable;
//import java.io.ByteArrayInputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.math.BigDecimal;
//import java.nio.file.Files;
//import java.nio.file.Paths;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.time.ZoneId;
//import java.util.*;
//
/// **
// * Excel 操作类
// * <p>
// * 提供类似'A13'列名方式操作单元格
// * 本类不会依赖任何除POI意外的工具类
// * 支持： 读取单元格，写入单元格，合并单元格，创建样式，单元格转换为列表等通用操作
// */
//public final class ExcelUtil {
//
//	private ExcelUtil() {
//	}
//
//
//	/**
//	 * 数据类型
//	 */
//	public enum DataType {
//		string,
//		date,
//		decimal,
//		formula,
//	}
//
//	/**
//	 * 读取一个excel文档,会自动判断是XLS/XLSX
//	 *
//	 * @param inputStream 输入数据
//	 * @return 读入的excel文档POI对象
//	 * @throws IOException 可能你的输入流不能使用
//	 */
//	public static Workbook readWorkbook(InputStream inputStream) throws IOException {
//		Workbook workbook = null;
//		FileMagic fileMagic = FileMagic.valueOf(inputStream);
//		if (Objects.equals(fileMagic, FileMagic.OLE2)) {
//			workbook = new HSSFWorkbook(inputStream);
//		} else if (Objects.equals(fileMagic, FileMagic.OOXML)) {
//			workbook = new XSSFWorkbook(inputStream);
//		}
//		if (null == workbook) {
//			throw new IllegalArgumentException("不能识别的excel类型");
//		}
//		return workbook;
//	}
//
//	/**
//	 * 从字节数组读取一个excel文档
//	 *
//	 * @param bytes excel数组
//	 * @return 读入的excel文档POI对象
//	 * @throws IOException 可能你的输入流不能使用
//	 */
//	public static Workbook readWorkbook(byte[] bytes) throws IOException {
//		return readWorkbook(new ByteArrayInputStream(bytes));
//	}
//
//	/**
//	 * 查找某一个列所在的位置
//	 *
//	 * @param sheet 一个工作页
//	 * @param flag  要找的单元格值标记
//	 * @return 找到的单元格
//	 */
//	public static Cell findCell(Sheet sheet, String flag) {
//		for (Row row : sheet) {
//			for (Cell cell : row) {
//				String str = (String) getCellValue(cell, ExcelUtil.DataType.string);
//				if (flag.equals(str)) {
//					return cell;
//				}
//			}
//		}
//		return null;
//	}
//
//
//	public static List<List<String>> toRows(Sheet sheet, String startCell, String endCell) {
//		int[] start = cellNameToIndex(startCell);
//		int[] end = cellNameToIndex(endCell);
//		return toRows(sheet, start[0], start[1], end[0], end[1]);
//	}
//
//	/**
//	 * 将excel一个区域的表格读取成行模式,并且用指定分隔符分割
//	 *
//	 * @param sheet     一个工作页
//	 * @param startCell 开始列
//	 * @param endCell   结束列
//	 * @return 读取到的行内容, 类似CSV格式
//	 */
//	private static List<List<String>> toRows(Sheet sheet, int startRow, int startCell, int endRow, int endCell) {
//		List<List<String>> table = new ArrayList<>();
//		for (int row = startRow; row < endRow; row++) {
//			List<String> dataRow = new ArrayList<>();
//			for (int cell = startCell; cell < endCell; cell++) {
//				for (CellRangeAddress mergedRegion : sheet.getMergedRegions()) {
//					if (mergedRegion.containsRow(row) && mergedRegion.containsColumn(cell)) {
//						if (row == mergedRegion.getFirstRow() && cell == mergedRegion.getFirstColumn()) {
//							String value = (String) getCellValue(sheet, row, cell, DataType.string);
//							dataRow.add(value);
//						}
//						break;
//					}
//				}
/// /				String value = (String) getCellValue(sheet, row, cell, DataType.string);
/// /				dataRow.add(value);
//			}
//			table.add(dataRow);
//		}
//		return table;
//	}
//
//
//	/**
//	 * 将excel的列名转换为数字索引,比如A转换为0
//	 *
//	 * @param cellName 列名
//	 * @return 下表索引
//	 */
//	public static int cellToIndex(String cellName) {
//		// 进制转换 a-z的24进制转换为10进制
//		char[] chs = cellName.toCharArray();
//		int digit = 0;
//
//		// B*26^2 + C*26^1 + F*26^0 = ((0*26 + B)*26 + C)*26 + F
//		for (char ch : chs) {
//			digit = digit * 26 + (ch - 'A' + 1);
//		}
//		return digit - 1;
//	}
//
//	/**
//	 * 将excel 的列号,转换成ABC
//	 *
//	 * @param columnIndex 列号
//	 * @return 列名
//	 */
//	public static String indexToCell(int columnIndex) {
//		if (columnIndex <= 0) {
//			return null;
//		}
//		StringBuilder columnStr = new StringBuilder();
//		columnIndex--;
//		do {
//			if (columnStr.length() > 0) {
//				columnIndex--;
//			}
//			columnStr.insert(0, ((char) (columnIndex % 26 + (int) 'A')));
//			columnIndex = (int) ((columnIndex - columnIndex % 26) / 26);
//		} while (columnIndex > 0);
//		return columnStr.toString();
//	}
//
//	/**
//	 * 制作一个字体配置
//	 *
//	 * @param workbook  工作簿对象
//	 * @param bold      是否粗体
//	 * @param fontName  字体名
//	 * @param size      字体大小
//	 * @param italic    是否斜体
//	 * @param color     字体颜色
//	 * @param underline 下画面
//	 * @return 字体
//	 */
//	public static Font makeFont(Workbook workbook, boolean bold, String fontName, int size, boolean italic, HSSFColor.HSSFColorPredefined color, boolean underline) {
//		Font font = workbook.createFont();
//		font.setBold(bold);
//		font.setFontName(fontName);
//		font.setFontHeightInPoints((short) size);
//		font.setItalic(italic);
//		font.setColor(color.getIndex());
//		if (underline)
//			font.setUnderline(Font.U_SINGLE);
//		return font;
//	}
//
//	/**
//	 * 制作一个字体配置
//	 *
//	 * @param workbook 工作簿对象
//	 * @param bold     是否粗体
//	 * @param fontName 字体名
//	 * @param size     字体大小
//	 * @return 字体
//	 */
//	public static Font makeFont(Workbook workbook, boolean bold, String fontName, int size) {
//		return makeFont(workbook, bold, fontName, size, false, HSSFColor.HSSFColorPredefined.BLACK, false);
//	}
//
//	/**
//	 * 制作一个单元格格式
//	 *
//	 * @param workbook   工作簿对象
//	 * @param horizontal 水平局中
//	 * @param vertical   垂直居中
//	 * @param wrapText   是否自动换行
//	 * @return 单元格格式
//	 */
//	public static CellStyle makeCellStyle(Workbook workbook, HorizontalAlignment horizontal, VerticalAlignment vertical, boolean wrapText) {
//		return makeCellStyle(workbook, horizontal, vertical, wrapText, null);
//	}
//
//	/**
//	 * 制作一个单元格格式
//	 *
//	 * @param workbook   工作簿对象
//	 * @param horizontal 水平局中
//	 * @param vertical   垂直居中
//	 * @param wrapText   是否自动换行
//	 * @param font       字体
//	 * @return 单元格格式
//	 */
//	public static CellStyle makeCellStyle(Workbook workbook, HorizontalAlignment horizontal, VerticalAlignment vertical, boolean wrapText, Font font) {
//		CellStyle cellStyle = workbook.createCellStyle();
//		cellStyle.setAlignment(horizontal);
//		cellStyle.setVerticalAlignment(vertical);
//		cellStyle.setWrapText(wrapText);
//		if (null != font) {
//			cellStyle.setFont(font);
//		}
//		return cellStyle;
//	}
//
//	/**
//	 * 合并单元格
//	 *
//	 * @param sheet     一个工作页
//	 * @param startCell 开始列
//	 * @param startRow  开始行
//	 * @param endCell   结束列
//	 * @param endRow    结束行
//	 */
//	public static CellRangeAddress mergeCell(Sheet sheet, int startRow, int startCell, int endRow, int endCell) {
//		CellRangeAddress cellRange = new CellRangeAddress(startRow, endRow, startCell, endCell);
//		sheet.addMergedRegion(cellRange);
//		return cellRange;
//	}
//
//
//	/**
//	 * 合并单元格
//	 *
//	 * @param sheet 一个工作页
//	 * @param start 开始坐标,比如:A0
//	 * @param end   结束坐标,比如B3
//	 */
//	public static CellRangeAddress mergeCell(Sheet sheet, String start, String end) {
//		int[] startPos = cellNameToIndex(start);
//		int[] endPos = cellNameToIndex(end);
//		return mergeCell(sheet, startPos[0], startPos[1], endPos[0], endPos[1]);
//	}
//
//
//	// A16 => 15:0
//	private static int[] cellNameToIndex(String cellName) {
//		int row = Integer.parseInt(cellName.toUpperCase(Locale.ROOT).replaceAll("[(A-Z)]", "")) - 1;
//		int cell = cellToIndex(cellName.toUpperCase(Locale.ROOT).replaceAll("[^(A-Z)]", ""));
//		return new int[]{row, cell};
//	}
//
//
//	public static String addCell(String cellName, int add) {
//		int[] pos = cellNameToIndex(cellName);
//		pos[1] += add;
//		return String.format("%s%d", indexToCell(pos[1] + 1), pos[0] + 1);
//	}
//
//
//	/**
//	 * 制作一个单元格
//	 *
//	 * @param sheet   工作页
//	 * @param rowNum  行
//	 * @param cellNum 列
//	 * @param style   格式
//	 * @return 单元格
//	 */
//	public static Cell makeCell(Sheet sheet, int rowNum, int cellNum, @Nullable CellStyle style) {
//		Row row = sheet.getRow(rowNum);
//		if (null == row) {
//			row = sheet.createRow(rowNum);
//		}
//		Cell cell = row.getCell(cellNum);
//		if (null == cell) {
//			cell = row.createCell(cellNum);
//		}
//		if (null != style) {
//			cell.setCellStyle(style);
//		}
//		return cell;
//	}
//
//	/**
//	 * 制作一个单元格
//	 *
//	 * @param sheet   工作页
//	 * @param rowNum  行
//	 * @param cellNum 列
//	 * @return 单元格
//	 */
//	public static Cell makeCell(Sheet sheet, int rowNum, int cellNum) {
//		return makeCell(sheet, rowNum, cellNum, null);
//	}
//
//	/**
//	 * 制作一个单元格
//	 *
//	 * @param sheet    工作页
//	 * @param cellName 单元格名,比如K13
//	 * @return 单元格
//	 */
//	public static Cell makeCell(Sheet sheet, String cellName) {
//		int[] indexes = cellNameToIndex(cellName);
//		return makeCell(sheet, indexes[0], indexes[1]);
//	}
//
//	/**
//	 * 制作一个单元格
//	 *
//	 * @param sheet    工作页
//	 * @param cellName 单元格名,比如K13
//	 * @param style    格式
//	 * @return 单元格
//	 */
//	public static Cell makeCell(Sheet sheet, String cellName, CellStyle style) {
//		int[] indexes = cellNameToIndex(cellName);
//		return makeCell(sheet, indexes[0], indexes[1], style);
//	}
//
//	/**
//	 * 向一个单元格写入数据,如果传入一个范围,则自动合并单元格
//	 *
//	 * @param sheet     工作页
//	 * @param startRow  开始行
//	 * @param startCell 开始列
//	 * @param endRow    结束行
//	 * @param endCell   结束列
//	 * @param value     写入内容
//	 * @param style     单元格样式
//	 * @return 写入的单元格
//	 */
//	public static Cell writeToCell(Sheet sheet, int startRow, int startCell, int endRow, int endCell, Object value, @Nullable CellStyle style) {
//		Cell cell = makeCell(sheet, startRow, startCell);
//
//		if (null != style) {
//			cell.setCellStyle(style);
//			Font font = sheet.getWorkbook().getFontAt(cell.getCellStyle().getFontIndexAsInt());
//			int fontHeight = font.getFontHeightInPoints();
//			if (cell.getRow().getHeightInPoints() < fontHeight) {
//				cell.getRow().setHeightInPoints((short) fontHeight);
//			}
//		}
//
//		if (value instanceof String) {
//			if (!((String) value).startsWith("=")) {
//				cell.setCellValue((String) value);
//			} else {
//				cell.setCellFormula(((String) value).substring(1));
//			}
//		} else if (value instanceof Date) {
//			cell.setCellValue((Date) value);
//		} else if (value instanceof Boolean) {
//			cell.setCellValue((Boolean) value);
//		} else if (value instanceof Calendar) {
//			cell.setCellValue((Calendar) value);
//		} else if (value instanceof LocalDate) {
//			cell.setCellValue((LocalDate) value);
//		} else if (value instanceof LocalDateTime) {
//			cell.setCellValue((LocalDateTime) value);
//		} else if (value instanceof RichTextString) {
//			cell.setCellValue((RichTextString) value);
//		} else if (value instanceof BigDecimal) {
//			cell.setCellValue(((BigDecimal) value).doubleValue());
//		} else if (value instanceof Double) {
//			cell.setCellValue((Double) value);
//		} else if (value instanceof Integer) {
//			cell.setCellValue(((Integer) value));
//		} else if (value instanceof Short) {
//			cell.setCellValue(((Short) value));
//		} else if (value instanceof Long) {
//			cell.setCellValue(((Long) value));
//		} else if (value instanceof Number) {
//			BigDecimal decimal = BigDecimal.valueOf(((Number) value).doubleValue());
//			cell.setCellValue(decimal.toPlainString());
//		} else {
//			if (null != value) {
//				cell.setCellValue(value.toString());
//			}
//		}
//
//
//		//  调整下格式
//		if (value instanceof Number) {
//			CellStyle cellStyle = cell.getCellStyle();
//			if (null == cellStyle) {
//				cellStyle = cell.getSheet().getWorkbook().createCellStyle();
//			}
/// /			cellStyle.setAlignment(HorizontalAlignment.RIGHT);
//			cell.setCellStyle(cellStyle);
//		}
//
//		boolean needMerge = (startRow != endRow || startCell != endCell);
//		if (needMerge) {
//			mergeCell(sheet, startRow, startCell, endRow, endCell);
//		}
//
//		return cell;
//
//	}
//
//	/**
//	 * 向一个单元格写入数据,如果传入一个范围,则自动合并单元格
//	 *
//	 * @param sheet 工作页
//	 * @param row   行
//	 * @param cell  列
//	 * @param value 写入内容
//	 * @param style 单元格样式
//	 * @return 写入的单元格
//	 */
//	public static Cell writeToCell(Sheet sheet, int row, int cell, Object value, @Nullable CellStyle style) {
//		return writeToCell(sheet, row, cell, row, cell, value, style);
//	}
//
//
//	/**
//	 * 向一个单元格写入数据,如果传入一个范围,则自动合并单元格
//	 *
//	 * @param sheet     工作页
//	 * @param startCell 开始列,比如K13
//	 * @param endCell   结束列,比如J14
//	 * @param value     写入内容
//	 * @param style     单元格样式
//	 * @return 写入的单元格
//	 */
//	public static Cell writeToCell(Sheet sheet, String startCell, String endCell, Object value, @Nullable CellStyle style) {
//		int[] startPos = cellNameToIndex(startCell);
//		int[] endPos = cellNameToIndex(endCell);
//		return writeToCell(sheet, startPos[0], startPos[1], endPos[0], endPos[1], value, style);
//	}
//
//	/**
//	 * 向一个单元格写入数据,如果传入一个范围,则自动合并单元格
//	 *
//	 * @param sheet 工作页
//	 * @param cell  单元格名
//	 * @param value 写入内容
//	 * @param style 单元格样式
//	 * @return 写入的单元格
//	 */
//	public static Cell writeToCell(Sheet sheet, String cell, Object value, @Nullable CellStyle style) {
//		int[] startPos = cellNameToIndex(cell);
//		return writeToCell(sheet, startPos[0], startPos[1], value, style);
//	}
//
//
//	/**
//	 * 所有单元格增加边框
//	 *
//	 * @param sheet  工作页
//	 * @param border 边框
//	 * @param color  颜色
//	 */
//	public static void fillAllBorder(Sheet sheet, BorderStyle border, IndexedColors color) {
//		//  全部加上边框
//		for (Row rows : sheet) {
//			for (Cell cell1 : rows) {
//				fillCellBorder(cell1, border, color);
//			}
//		}
//
//		//  合并单元格加边框
//		for (CellRangeAddress mergedRegion : sheet.getMergedRegions()) {
//			fillRegionBorder(sheet, mergedRegion, border, color);
//
//		}
//
//	}
//
//	/**
//	 * 给合并的单元格增加边框
//	 *
//	 * @param sheet        工作页
//	 * @param mergedRegion 合并区域
//	 * @param border       边框
//	 * @param color        颜色
//	 */
//	public static void fillRegionBorder(Sheet sheet, CellRangeAddress mergedRegion, BorderStyle border, IndexedColors color) {
//		RegionUtil.setBorderTop(border, mergedRegion, sheet);
//		RegionUtil.setBorderBottom(border, mergedRegion, sheet);
//		RegionUtil.setBorderLeft(border, mergedRegion, sheet);
//		RegionUtil.setBorderRight(border, mergedRegion, sheet);
//
//		RegionUtil.setBottomBorderColor(color.getIndex(), mergedRegion, sheet);
//		RegionUtil.setLeftBorderColor(color.getIndex(), mergedRegion, sheet);
//		RegionUtil.setRightBorderColor(color.getIndex(), mergedRegion, sheet);
//		RegionUtil.setTopBorderColor(color.getIndex(), mergedRegion, sheet);
//	}
//
//	/**
//	 * 给合单元格增加边框
//	 *
//	 * @param cell   单元格
//	 * @param border 边框
//	 * @param color  颜色
//	 */
//	public static void fillCellBorder(Cell cell, BorderStyle border, IndexedColors color) {
//		cell.getCellStyle().setBorderBottom(border);
//		cell.getCellStyle().setBorderLeft(border);
//		cell.getCellStyle().setBorderRight(border);
//		cell.getCellStyle().setBorderTop(border);
//
//		cell.getCellStyle().setBottomBorderColor(color.getIndex());
//		cell.getCellStyle().setLeftBorderColor(color.getIndex());
//		cell.getCellStyle().setRightBorderColor(color.getIndex());
//		cell.getCellStyle().setTopBorderColor(color.getIndex());
//	}
//
//	/**
//	 * 获取单元格的值
//	 *
//	 * @param sheet     工作页
//	 * @param rowIndex  行号
//	 * @param cellIndex 列号
//	 * @param dataType  数据类型
//	 * @return 数据值
//	 */
//	public static Object getCellValue(Sheet sheet, int rowIndex, int cellIndex, DataType dataType) {
//
//
//		Cell cell;
//
//
//		//  处理合并单元格
//		for (CellRangeAddress mergedRegion : sheet.getMergedRegions()) {
//			if (mergedRegion.containsRow(rowIndex) && mergedRegion.containsColumn(cellIndex)) {
//				rowIndex = mergedRegion.getFirstRow();
//				cellIndex = mergedRegion.getFirstColumn();
//				break;
//			}
//		}
//		cell = sheet.getRow(rowIndex).getCell(cellIndex);
//		return getCellValue(cell, dataType);
//	}
//
//	/**
//	 * 获取单元格的值
//	 *
//	 * @param cell     单元格
//	 * @param dataType 数据类型
//	 * @return 数据值
//	 */
//	public static Object getCellValue(Cell cell, DataType dataType) {
//		try {
//			if (null == cell) {
//				switch (dataType) {
//					case date:
//					case string:
//						return null;
//					case decimal:
//					case formula:
//						return BigDecimal.ZERO;
//				}
//			}
//
//			Object value = null;
//			CellType cellType = cell.getCellType();
//
//			switch (dataType) {
//				case date:
//					Date date = cell.getDateCellValue();
//					if (null == date) {
//						return null;
//					}
//					value = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//					break;
//
//
//				case decimal:
//					switch (cellType) {
//						case STRING:
//							String str = cell.getStringCellValue();
//							if (null == str || str.isEmpty()) {
//								return null;
//							}
//							value = BigDecimal.valueOf(Double.parseDouble(str));
//							break;
//						case NUMERIC:
//						case FORMULA:
//							value = BigDecimal.valueOf(cell.getNumericCellValue());
//							break;
//						case BOOLEAN:
//							value = BigDecimal.valueOf(cell.getBooleanCellValue() ? 0d : 1D);
//							break;
//						case BLANK:
//						case ERROR:
//						case _NONE:
//							break;
//					}
//					if (value == null) {
//						value = BigDecimal.ZERO;
//					}
//					break;
//
//				case string:
//
//					switch (cellType) {
//						case STRING:
//							value = cell.getStringCellValue();
//							break;
//						case NUMERIC:
//							value = BigDecimal.valueOf(cell.getNumericCellValue()).stripTrailingZeros().toPlainString();
//							break;
//						case BOOLEAN:
//							value = cell.getBooleanCellValue() ? "true" : "false";
//							break;
//						case FORMULA:
//							value = cell.getCellFormula();
//							break;
//						case BLANK:
//						case ERROR:
//						case _NONE:
//							break;
//					}
//					break;
//			}
//			return value;
//		} catch (Exception e) {
//			throw new IllegalStateException(String.format("无法解析单元格的值[%s],行:%d,列:%d", cell, cell.getRowIndex(), cell.getColumnIndex()), e);
//		}
//	}
//
//	/**
//	 * 获取单元格的值
//	 *
//	 * @param sheet    工作页
//	 * @param cellName 单元格的名
//	 * @param dataType 数据类型
//	 * @return 数据值
//	 */
//	public static Object getCellValue(Sheet sheet, String cellName, DataType dataType) {
//		int[] pos = cellNameToIndex(cellName);
//		return getCellValue(sheet, pos[0], pos[1], dataType);
//	}
//
//	/**
//	 * 合并单元格,根据给定的依据列,如果内容都相同,则合并目标列
//	 * 比如 A B 都是1 则合并C D
//	 *
//	 * @param sheet     工作页
//	 * @param startRow  开始行, 不限制则传入0
//	 * @param endRow    结束行, 不限制则传入-1
//	 * @param according 依据的列
//	 * @param operation 要合并的列
//	 */
//	public static void mergeByCellEquals(Sheet sheet, int startRow, int endRow, String[] according, String[] operation) {
//		//  找到的要合并的结果
//		List<int[]> merges = new ArrayList<>();
//
//		// 处理逻辑: 从第一行开始,向下查找于这一行不同的行作为合并结束行, 标记好合并的开始和结束之后继续循环查找,最后合并标记的行
//
//
//		//  存放当前值的
//		int mergeStartRow = startRow;
//		int mergeEndRow;
//		List<String> startRowValues = new ArrayList<>(according.length);
//
//		int lastRowNum = sheet.getLastRowNum();
//		if(endRow>0){
//			lastRowNum=Math.min(lastRowNum,endRow);
//		}
//
//		for (int rowIdx = startRow; rowIdx <= lastRowNum; rowIdx++) {
//			// 采集这一行的值
//			List<String> currentRowValues = new ArrayList<>(according.length);
//
//			for (String cellName : according) {
//				int cellIdx = cellToIndex(cellName);
//				Cell cell = SheetUtil.getCell(sheet, rowIdx, cellIdx);
//
//				if (cell.getCellType() == CellType.NUMERIC) {
//					currentRowValues.add(String.valueOf(cell.getNumericCellValue()));
//				} else if (cell.getCellType() == CellType.FORMULA) {
//					currentRowValues.add(cell.getCellFormula());
//				} else {
//					currentRowValues.add(cell.getStringCellValue());
//				}
//			}
//
//			// 第一行
//			if (rowIdx == startRow) {
//				startRowValues.addAll(currentRowValues);
//				continue;
//			}
//
//			// 上一行于当前行不同, 或者是已经到达最后一行
//			// 准备从上一行往上合并,
//			// 如果合并的结束行,大于合并的开始行,则表示至少是2行,则进行合并
//			// 标记合并之后,从当前行重新开始,记录合并开始行是当前行,合并开始行的数据是当前行
//			if (!startRowValues.equals(currentRowValues)) {
//				mergeEndRow = rowIdx - 1;
//
//				if (mergeEndRow - mergeStartRow > 0) {
//					merges.add(new int[]{mergeStartRow, mergeEndRow});
//				}
//
//				startRowValues.clear();
//				startRowValues.addAll(currentRowValues);
//				mergeStartRow = rowIdx;
//			}
//
//			//  最后一行
//			if ((rowIdx == lastRowNum || rowIdx == endRow) && startRowValues.equals(currentRowValues)) {
//				mergeEndRow = lastRowNum;
//
//				if (mergeEndRow - mergeStartRow > 0) {
//					merges.add(new int[]{mergeStartRow, mergeEndRow});
//				}
//			}
//		}
//
//		for (int[] merge : merges) {
//			for (String cellName : operation) {
//				CellRangeAddress rangeAddress = mergeCell(sheet, merge[0], cellToIndex(cellName), merge[1], cellToIndex(cellName));
//				Cell cell = SheetUtil.getCell(sheet, rangeAddress.getFirstRow(), rangeAddress.getFirstColumn());
//				cell.getCellStyle().setVerticalAlignment(VerticalAlignment.CENTER);
//			}
//		}
//	}
//
//	/**
//	 * 合并单元格,根据给定的依据列,如果内容都相同,则合并目标列
//	 * 比如 A B 都是1 则合并C D
//	 *
//	 * @param sheet     工作页
//	 * @param according 依据的列
//	 * @param operation 要合并的列
//	 */
//	public static void mergeByCellEquals(Sheet sheet, String[] according, String[] operation) {
//		mergeByCellEquals(sheet, 0, -1, according, operation);
//	}
//
//
//}
