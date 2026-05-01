package com.motiveschina.erp.application.service.support;

import com.motiveschina.erp.domain.financial.invoice.Invoice;
import com.motiveschina.erp.domain.financial.invoice.InvoiceItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 电子发票 PDF 文本解析，产出领域实体 {@link Invoice} 与 {@link InvoiceItem}（未持久化前 invoice 关联为空）。
 */
public final class InvoicePdfParser {

    public record InvoicePdfParseResult(Invoice invoice, List<InvoiceItem> items) {
    }

    private static String preProcessText(String text) {
        text = text.replaceAll("　", " ");
        String[] lines = text.split("\\r?\\n");
        StringBuilder sb = new StringBuilder();
        for (String line : lines) {
            String processedLine = line.trim().replaceAll(" +", " ");
            sb.append(processedLine).append("\n");
        }
        return sb.toString();
    }

    private static final Pattern INVOICE_NO_PATTERN = Pattern.compile("发票号码：\\s*(\\d+)");
    private static final Pattern INVOICE_DATE_PATTERN = Pattern.compile("开票日期：\\s*(\\d{4}年\\d{2}月\\d{2}日)");
    /** 票面「名称：」按出现顺序：第 1 个为购买方名称，第 2 个为销售方名称（与「买/售」拆行排版无关） */
    private static final Pattern NAME_AFTER_COLON_PATTERN = Pattern.compile("名称：([^\\s　]+)");
    private static final Pattern CREDIT_CODE_PATTERN = Pattern.compile("统一社会信用代码/纳税人识别号：([0-9A-Z]+)");
    private static final Pattern ITEM_HEADER_PATTERN = Pattern.compile("项目名称\\s+规格型号\\s+单\\s*位\\s+数\\s*量\\s+单\\s*价\\s+金\\s*额\\s+税率/征收率\\s+税\\s*额");
    private static final Pattern TOTAL_PRICE_TAX_PATTERN = Pattern.compile("价税合计.*?（小写）¥\\s*(\\d+\\.\\d+)");
    private static final Pattern CHINESE_DATE_PATTERN = Pattern.compile("(\\d{4})年(\\d{2})月(\\d{2})日");

    public static InvoicePdfParseResult parseInvoicePdf(byte[] pdfBytes) throws IOException {
        String rawText;
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes))) {
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            rawText = stripper.getText(document);
        }
        return parseFromRawText(rawText);
    }

    private static InvoicePdfParseResult parseFromRawText(String rawText) {
        if (rawText.isBlank()) {
            throw new RuntimeException("PDF文本提取为空");
        }
        String pdfText = preProcessText(rawText);

        Invoice invoice = Invoice.create();

        Matcher invoiceNoMatcher = INVOICE_NO_PATTERN.matcher(pdfText);
        if (invoiceNoMatcher.find()) {
            invoice.setInvoiceNo(invoiceNoMatcher.group(1));
        }
        Matcher invoiceDateMatcher = INVOICE_DATE_PATTERN.matcher(pdfText);
        if (invoiceDateMatcher.find()) {
            invoice.setInvoiceDate(parseChineseInvoiceDate(invoiceDateMatcher.group(1)));
        }

        Matcher nameMatcher = NAME_AFTER_COLON_PATTERN.matcher(pdfText);
        if (nameMatcher.find()) {
            invoice.setBuyName(nameMatcher.group(1).trim());
        }
        if (nameMatcher.find()) {
            invoice.setSellName(nameMatcher.group(1).trim());
        }

        Matcher creditCodeMatcher = CREDIT_CODE_PATTERN.matcher(pdfText);
        int codeCount = 0;
        while (creditCodeMatcher.find()) {
            codeCount++;
            if (codeCount == 1) {
                invoice.setBuyNo(creditCodeMatcher.group(1));
            } else if (codeCount == 2) {
                invoice.setSellNo(creditCodeMatcher.group(1));
                break;
            }
        }

        List<InvoiceItem> itemList = parseInvoiceItems(pdfText);
        for (InvoiceItem item : itemList) {
            item.setInvoice(invoice);
        }
        BigDecimal sumAmount = BigDecimal.ZERO;
        BigDecimal sumTax = BigDecimal.ZERO;
        for (InvoiceItem item : itemList) {
            if (item.getAmount() != null) {
                sumAmount = sumAmount.add(item.getAmount());
            }
            if (item.getTax() != null) {
                sumTax = sumTax.add(item.getTax());
            }
        }
        invoice.setAmount(sumAmount);
        invoice.setTax(sumTax);

        Matcher totalMatcher = TOTAL_PRICE_TAX_PATTERN.matcher(pdfText);
        if (totalMatcher.find()) {
            BigDecimal total = parseDecimal(totalMatcher.group(1));
            invoice.setTotalAmount(total);
            invoice.setSurplusAmount(total);
        }
        return new InvoicePdfParseResult(invoice, itemList);
    }

    private static List<InvoiceItem> parseInvoiceItems(String pdfText) {
        List<InvoiceItem> itemList = new ArrayList<>();
        Matcher headerMatcher = ITEM_HEADER_PATTERN.matcher(pdfText);
        if (!headerMatcher.find()) {
            return itemList;
        }

        String itemContent = pdfText.substring(headerMatcher.end());
        String[] lines = itemContent.split("\\r?\\n");

        // PDFBox 提取后的发票明细常见问题：
        // 1) 规格型号跨行（如 slater 105* / 下一行 66cm/7道）
        // 2) 数值列顺序不稳定：有的为「单位 数量 单价 金额 税率 税额」，有的会变成「税率 单位 金额 税额 单价 数量」
        // 因此改为“状态机”解析：遇到项目名称行开始收集规格型号，遇到税率行/含税率行则落库一条 item。
        String currentName = null;
        StringBuilder currentSize = new StringBuilder();
        InvoiceItem lastAdded = null;
        boolean reachedRemarksOrFooter = false;

        for (String rawLine : lines) {
            if (reachedRemarksOrFooter) {
                break;
            }
            String line = rawLine == null ? "" : rawLine.trim();
            if (line.isBlank()) {
                continue;
            }
            // 明细表体的结束信号：进入“合计/价税合计/备注/页脚”等区域后，后续文本都不应再参与明细解析
            if (isEndOfItemsLine(line)) {
                reachedRemarksOrFooter = true;
                continue;
            }

            String[] tokens = line.split(" ");
            if (tokens.length == 0) {
                continue;
            }

            boolean isNameLine = tokens[0].contains("*") || line.startsWith("*");
            int rateIdx = indexOfRateToken(tokens);

            // 名称行（新明细开始）
            if (isNameLine && rateIdx < 0) {
                currentName = tokens[0];
                currentSize.setLength(0);
                if (tokens.length > 1) {
                    currentSize.append(joinTokens(tokens, 1, tokens.length));
                }
                continue;
            }

            // 名称行且同一行带税率（但规格型号可能在下一行续写）
            if (isNameLine && rateIdx >= 0) {
                currentName = tokens[0];
                currentSize.setLength(0);

                ParsedRateLine parsed = parseRateLine(tokens, rateIdx);
                if (parsed == null) {
                    // 兜底：先把税率前面的都当作规格型号
                    if (rateIdx > 1) {
                        currentSize.append(joinTokens(tokens, 1, rateIdx));
                    }
                    continue;
                }
                if (parsed.unitIdx > 1) {
                    currentSize.append(joinTokens(tokens, 1, parsed.unitIdx));
                }

                InvoiceItem item = buildItem(currentName, currentSize.toString(), parsed);
                if (item != null) {
                    itemList.add(item);
                    lastAdded = item;
                }
                currentName = null;
                currentSize.setLength(0);
                continue;
            }

            // 税率行（落地一条明细）
            if (rateIdx >= 0) {
                if (currentName == null || currentName.isBlank()) {
                    continue;
                }
                ParsedRateLine parsed = parseRateLine(tokens, rateIdx);
                if (parsed == null) {
                    continue;
                }
                InvoiceItem item = buildItem(currentName, currentSize.toString(), parsed);
                if (item != null) {
                    itemList.add(item);
                    lastAdded = item;
                }
                currentName = null;
                currentSize.setLength(0);
                continue;
            }

            // 规格型号跨行续写：
            // - 如果正在收集当前 item 的规格型号，拼接到 currentSize
            // - 如果刚刚落地了一条 item（同一行含税率），且下一行是规格型号续写，也要拼接到上一条 item 的 size
            if (currentName != null && !currentName.isBlank()) {
                appendWithSpace(currentSize, line);
            } else if (lastAdded != null && isLikelySizeContinuation(line)) {
                String existing = lastAdded.getSize() == null ? "" : lastAdded.getSize().trim();
                lastAdded.setSize((existing.isBlank() ? line : existing + " " + line).trim());
            }
        }
        return itemList;
    }

    private record ParsedRateLine(
        int unitIdx,
        BigDecimal rate,
        String unit,
        BigDecimal qty,
        BigDecimal price,
        BigDecimal amount,
        BigDecimal tax
    ) {
    }

    private static InvoiceItem buildItem(String name, String size, ParsedRateLine parsed) {
        if (parsed == null) return null;
        if (parsed.amount == null || parsed.amount.signum() == 0) return null;

        InvoiceItem item = new InvoiceItem();
        item.setName(name == null ? "" : name.trim());
        item.setSize(size == null ? "" : size.trim());
        item.setUnit(parsed.unit == null ? "" : parsed.unit.trim());
        item.setNumber(parsed.qty == null ? BigDecimal.ZERO : parsed.qty);
        item.setPrice(parsed.price == null ? BigDecimal.ZERO : parsed.price);
        item.setAmount(parsed.amount);
        item.setRate(parsed.rate == null ? BigDecimal.ZERO : parsed.rate);
        item.setTax(parsed.tax == null ? BigDecimal.ZERO : parsed.tax);
        item.setSurplusQty(item.getNumber());
        item.setSurplusAmount(item.getAmount().add(item.getTax()));
        return item;
    }

    /**
     * 兼容两种常见列顺序：
     * - A: 单位 数量 单价 金额 税率 税额（税率在行尾）
     * - B: 税率 单位 金额 税额 单价 数量（税率在行首）
     */
    private static ParsedRateLine parseRateLine(String[] tokens, int rateIdx) {
        // A: ... unit qty price amount rate tax
        ParsedRateLine a = null;
        if (rateIdx - 4 >= 0 && rateIdx + 1 < tokens.length) {
            String unit = tokens[rateIdx - 4];
            BigDecimal qty = parseDecimal(tokens[rateIdx - 3]);
            BigDecimal price = parseDecimal(tokens[rateIdx - 2]);
            BigDecimal amount = parseDecimal(tokens[rateIdx - 1]);
            BigDecimal rate = parseDecimal(tokens[rateIdx].replace("%", "").replace("％", ""));
            BigDecimal tax = parseDecimal(tokens[rateIdx + 1]);
            a = new ParsedRateLine(rateIdx - 4, rate, unit, qty, price, amount, tax);
        }

        // B: rate unit amount tax price qty ...
        ParsedRateLine b = null;
        if (rateIdx + 5 < tokens.length) {
            BigDecimal rate = parseDecimal(tokens[rateIdx].replace("%", "").replace("％", ""));
            String unit = tokens[rateIdx + 1];
            BigDecimal amount = parseDecimal(tokens[rateIdx + 2]);
            BigDecimal tax = parseDecimal(tokens[rateIdx + 3]);
            BigDecimal price = parseDecimal(tokens[rateIdx + 4]);
            BigDecimal qty = parseDecimal(tokens[rateIdx + 5]);
            b = new ParsedRateLine(rateIdx + 1, rate, unit, qty, price, amount, tax);
        }

        ParsedRateLine best = chooseBetter(a, b);
        if (best == null) return null;
        if (best.amount == null || best.amount.signum() == 0) return null;
        return best;
    }

    private static ParsedRateLine chooseBetter(ParsedRateLine a, ParsedRateLine b) {
        int sa = scoreParsed(a);
        int sb = scoreParsed(b);
        if (sa == 0 && sb == 0) return null;
        return sa >= sb ? a : b;
    }

    private static int scoreParsed(ParsedRateLine p) {
        if (p == null) return 0;
        int score = 0;
        if (p.amount != null && p.amount.signum() > 0) score += 3;
        if (p.qty != null && p.qty.signum() > 0) score += 2;
        if (p.price != null && p.price.signum() >= 0) score += 1;
        if (p.tax != null && p.tax.signum() >= 0) score += 1;
        if (p.rate != null && p.rate.signum() >= 0 && p.rate.compareTo(new BigDecimal("100")) <= 0) score += 1;
        if (p.unit != null && !p.unit.isBlank()) score += 1;
        return score;
    }

    private static int indexOfRateToken(String[] tokens) {
        for (int i = 0; i < tokens.length; i++) {
            String t = tokens[i] == null ? "" : tokens[i].trim();
            if (t.isBlank()) continue;
            if (t.endsWith("%") || t.endsWith("％")) {
                String n = t.substring(0, t.length() - 1).trim();
                if (n.matches("\\d+(\\.\\d+)?")) {
                    return i;
                }
            }
        }
        return -1;
    }

    private static String joinTokens(String[] tokens, int fromInclusive, int toExclusive) {
        StringBuilder sb = new StringBuilder();
        for (int i = fromInclusive; i < toExclusive; i++) {
            String t = tokens[i] == null ? "" : tokens[i].trim();
            if (t.isBlank()) continue;
            if (!sb.isEmpty()) sb.append(" ");
            sb.append(t);
        }
        return sb.toString();
    }

    private static void appendWithSpace(StringBuilder sb, String s) {
        if (s == null) return;
        String t = s.trim();
        if (t.isBlank()) return;
        if (!sb.isEmpty()) sb.append(" ");
        sb.append(t);
    }

    private static boolean isLikelySizeContinuation(String line) {
        if (line == null) return false;
        String t = line.trim();
        if (t.isBlank()) return false;
        if (t.contains("合 计") || t.contains("价税合计") || t.contains("备 注") || t.contains("开票人")) return false;
        // 常见规格型号续行特征：含 cm/mm、下划线、斜杠、连字符、字母数字混排等
        return t.contains("/") || t.toLowerCase().contains("cm") || t.toLowerCase().contains("mm") ||
            t.contains("_") || t.contains("-") || t.matches(".*[A-Za-z].*");
    }

    private static boolean isEndOfItemsLine(String line) {
        if (line == null) return true;
        String t = line.trim();
        if (t.isBlank()) return false;
        if (t.contains("合 计") || t.contains("价税合计")) return true;
        // 备注区域（有的 PDF 会拆成两行：备 / 注）
        if (t.contains("备 注") || t.equals("备") || t.equals("注") || t.startsWith("备注")) return true;
        // 页脚/落款/下载信息等
        if (t.contains("开票人") || t.contains("下载次数")) return true;
        if (t.startsWith("销售方地址") || t.startsWith("购方开户银行") || t.startsWith("销方开户银行")) return true;
        // 备注区常见的单据号/外部编号，如 MP262500077（应视为备注，不属于明细）
        if (t.matches("(?i)^MP\\d+$")) return true;
        return false;
    }

    private static LocalDate parseChineseInvoiceDate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        Matcher m = CHINESE_DATE_PATTERN.matcher(raw.trim());
        if (!m.find()) {
            return null;
        }
        try {
            return LocalDate.of(
                Integer.parseInt(m.group(1)),
                Integer.parseInt(m.group(2)),
                Integer.parseInt(m.group(3)));
        } catch (Exception e) {
            return null;
        }
    }

    private static BigDecimal parseDecimal(String s) {
        if (s == null || s.isBlank()) {
            return BigDecimal.ZERO;
        }
        String t = s.trim().replace(",", "").replace("%", "").replace("％", "");
        try {
            return new BigDecimal(t);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

//    public static void main(String[] args) {
//        try {
//            File pdfFile = new File("C:\\Users\\Lenovo\\Desktop\\MP245000096伟星18634929.pdf");
//            InvoicePdfParseResult result = parseInvoicePdf(pdfFile);
//            Invoice invoice = result.invoice();
//            System.out.println("===== 发票基础信息 =====");
//            System.out.println("发票号码：" + invoice.getInvoiceNo());
//            System.out.println("开票日期：" + invoice.getInvoiceDate());
//            System.out.println("购买方名称：" + invoice.getBuyName());
//            System.out.println("购买方税号：" + invoice.getBuyNo());
//            System.out.println("销售方名称：" + invoice.getSellName());
//            System.out.println("销售方税号：" + invoice.getSellNo());
//            System.out.println("价税合计：" + invoice.getTotalAmount());
//
//            System.out.println("\n===== 发票明细 =====");
//            List<InvoiceItem> items = result.items();
//            for (int i = 0; i < items.size(); i++) {
//                InvoiceItem item = items.get(i);
//                System.out.println("第" + (i + 1) + "条明细：");
//                System.out.println("项目名称：" + item.getName());
//                System.out.println("规格型号：【" + item.getSize() + "】");
//                System.out.println("单位：" + item.getUnit());
//                System.out.println("数量：" + item.getNumber());
//                System.out.println("单价：" + item.getPrice());
//                System.out.println("金额：" + item.getAmount());
//                System.out.println("税率：" + item.getRate());
//                System.out.println("税额：" + item.getTax());
//                System.out.println("------------------------");
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
}
