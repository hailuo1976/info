package com.company.audit.report;

import com.company.audit.model.AuditDetail;
import com.company.audit.model.AuditResult;
import com.company.audit.model.AuditSummary;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Generator for audit reports in various formats.
 * 
 * <p>This class generates audit reports in HTML, JSON, and Excel formats.</p>
 * 
 * @author Audit Team
 * @version 1.0.0
 */
public class ReportGenerator {

    private static final Logger logger = LoggerFactory.getLogger(ReportGenerator.class);

    private final String outputDirectory;
    private final DateTimeFormatter dateFormatter;
    private final DateTimeFormatter fileDateFormatter;

    /**
     * Creates a ReportGenerator with the specified output directory.
     *
     * @param outputDirectory The directory for output files
     */
    public ReportGenerator(String outputDirectory) {
        this.outputDirectory = outputDirectory;
        this.dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        this.fileDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
        
        ensureOutputDirectory();
    }

    /**
     * Ensures the output directory exists.
     */
    private void ensureOutputDirectory() {
        File dir = new File(outputDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * Generates a report in the specified format.
     *
     * @param result The audit result
     * @param format The output format (html, json, excel)
     * @return The path to the generated report file
     * @throws ReportException If generation fails
     */
    public String generateReport(AuditResult result, String format) throws ReportException {
        String timestamp = LocalDateTime.now().format(fileDateFormatter);
        String filename = "audit_report_" + timestamp;
        
        switch (format.toLowerCase()) {
            case "html":
                return generateHtmlReport(result, filename + ".html");
            case "json":
                return generateJsonReport(result, filename + ".json");
            case "excel":
            case "xlsx":
                return generateExcelReport(result, filename + ".xlsx");
            default:
                throw new ReportException("Unsupported format: " + format);
        }
    }

    /**
     * Generates an HTML report.
     *
     * @param result   The audit result
     * @param filename The output filename
     * @return The path to the generated file
     * @throws ReportException If generation fails
     */
    private String generateHtmlReport(AuditResult result, String filename) throws ReportException {
        String filepath = outputDirectory + File.separator + filename;
        
        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(filepath), StandardCharsets.UTF_8))) {
            
            writer.println("<!DOCTYPE html>");
            writer.println("<html lang=\"zh-CN\">");
            writer.println("<head>");
            writer.println("    <meta charset=\"UTF-8\">");
            writer.println("    <title>开源组件审计报告</title>");
            writer.println("    <style>");
            writer.println(getHtmlStyles());
            writer.println("    </style>");
            writer.println("</head>");
            writer.println("<body>");
            
            writeHtmlHeader(writer, result);
            writeHtmlSummary(writer, result.getSummary());
            writeHtmlDetails(writer, result.getDetails());
            writeHtmlRecommendations(writer, result);
            
            writer.println("</body>");
            writer.println("</html>");
            
            logger.info("Generated HTML report: {}", filepath);
            return filepath;
            
        } catch (IOException e) {
            throw new ReportException("Failed to generate HTML report", e);
        }
    }

    /**
     * Writes the HTML header section.
     */
    private void writeHtmlHeader(PrintWriter writer, AuditResult result) {
        writer.println("    <div class=\"header\">");
        writer.println("        <h1>开源组件审计报告</h1>");
        writer.println("        <div class=\"scan-info\">");
        writer.println("            <p><strong>扫描时间:</strong> " + 
                result.getScanTime().format(dateFormatter) + "</p>");
        writer.println("            <p><strong>仓库地址:</strong> " + 
                escapeHtml(result.getRepository()) + "</p>");
        writer.println("            <p><strong>分支:</strong> " + 
                escapeHtml(result.getBranch()) + "</p>");
        writer.println("            <p><strong>提交:</strong> " + 
                escapeHtml(result.getCommit()) + "</p>");
        if (result.getBaseCommit() != null) {
            writer.println("            <p><strong>基准提交:</strong> " + 
                    escapeHtml(result.getBaseCommit()) + "</p>");
        }
        writer.println("        </div>");
        writer.println("    </div>");
    }

    /**
     * Writes the HTML summary section.
     */
    private void writeHtmlSummary(PrintWriter writer, AuditSummary summary) {
        writer.println("    <div class=\"summary\">");
        writer.println("        <h2>审计摘要</h2>");
        writer.println("        <table>");
        writer.println("            <tr><th>总依赖数</th><td>" + 
                summary.getTotalDependencies() + "</td></tr>");
        writer.println("            <tr><th>新增依赖</th><td class=\"highlight\">" + 
                summary.getNewDependencies() + "</td></tr>");
        writer.println("            <tr><th>已审批</th><td class=\"approved\">" + 
                summary.getApprovedDependencies() + " ✓</td></tr>");
        writer.println("            <tr><th>待审批</th><td class=\"pending\">" + 
                summary.getPendingDependencies() + " ⚠</td></tr>");
        writer.println("            <tr><th>已拒绝</th><td class=\"rejected\">" + 
                summary.getRejectedDependencies() + " ✗</td></tr>");
        writer.println("        </table>");
        writer.println("    </div>");
    }

    /**
     * Writes the HTML details section.
     */
    private void writeHtmlDetails(PrintWriter writer, List<AuditDetail> details) {
        writer.println("    <div class=\"details\">");
        writer.println("        <h2>新增依赖详情</h2>");
        
        if (details.isEmpty()) {
            writer.println("        <p>无新增依赖</p>");
        } else {
            writer.println("        <table>");
            writer.println("            <tr>");
            writer.println("                <th>状态</th>");
            writer.println("                <th>组件坐标</th>");
            writer.println("                <th>范围</th>");
            writer.println("                <th>说明</th>");
            writer.println("                <th>建议</th>");
            writer.println("            </tr>");
            
            for (AuditDetail detail : details) {
                if (detail.isNew()) {
                    String statusClass = getStatusClass(detail.getStatus());
                    writer.println("            <tr class=\"" + statusClass + "\">");
                    writer.println("                <td>" + detail.getStatusIcon() + " " + 
                            detail.getStatus() + "</td>");
                    writer.println("                <td><code>" + 
                            escapeHtml(detail.getDependency().getCoordinate()) + "</code></td>");
                    writer.println("                <td>" + 
                            escapeHtml(detail.getDependency().getScope()) + "</td>");
                    writer.println("                <td>" + 
                            escapeHtml(getDetailDescription(detail)) + "</td>");
                    writer.println("                <td>" + 
                            escapeHtml(detail.getRecommendation()) + "</td>");
                    writer.println("            </tr>");
                }
            }
            
            writer.println("        </table>");
        }
        
        writer.println("    </div>");
    }

    /**
     * Writes the HTML recommendations section.
     */
    private void writeHtmlRecommendations(PrintWriter writer, AuditResult result) {
        writer.println("    <div class=\"recommendations\">");
        writer.println("        <h2>风险建议</h2>");
        
        int recommendationNum = 1;
        for (AuditDetail detail : result.getDetails()) {
            if (detail.getStatus() == AuditDetail.AuditStatus.REJECTED) {
                writer.println("        <p class=\"rejected-item\">" + recommendationNum + ". " + 
                        escapeHtml(detail.getRecommendation()) + "</p>");
                recommendationNum++;
            }
        }
        
        for (AuditDetail detail : result.getDetails()) {
            if (detail.getStatus() == AuditDetail.AuditStatus.PENDING && detail.isNew()) {
                writer.println("        <p class=\"pending-item\">" + recommendationNum + ". " + 
                        escapeHtml(detail.getDependency().getCoordinate()) + " 需要提交审批</p>");
                recommendationNum++;
            }
        }
        
        if (recommendationNum == 1) {
            writer.println("        <p>无风险建议</p>");
        }
        
        writer.println("    </div>");
    }

    /**
     * Returns the CSS styles for HTML report.
     */
    private String getHtmlStyles() {
        return "body { font-family: 'Microsoft YaHei', Arial, sans-serif; margin: 20px; background: #f5f5f5; }\n" +
                ".header { background: #fff; padding: 20px; border-radius: 8px; margin-bottom: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }\n" +
                ".header h1 { color: #333; margin: 0 0 15px 0; }\n" +
                ".scan-info p { margin: 5px 0; color: #666; }\n" +
                ".summary { background: #fff; padding: 20px; border-radius: 8px; margin-bottom: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }\n" +
                ".summary h2 { color: #333; margin: 0 0 15px 0; }\n" +
                ".summary table { width: 100%; border-collapse: collapse; }\n" +
                ".summary th, .summary td { padding: 10px; text-align: left; border-bottom: 1px solid #eee; }\n" +
                ".summary th { width: 150px; color: #666; }\n" +
                ".highlight { background: #fff3cd; }\n" +
                ".approved { color: #28a745; font-weight: bold; }\n" +
                ".pending { color: #ffc107; font-weight: bold; }\n" +
                ".rejected { color: #dc3545; font-weight: bold; }\n" +
                ".details { background: #fff; padding: 20px; border-radius: 8px; margin-bottom: 20px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }\n" +
                ".details h2 { color: #333; margin: 0 0 15px 0; }\n" +
                ".details table { width: 100%; border-collapse: collapse; }\n" +
                ".details th, .details td { padding: 12px; text-align: left; border-bottom: 1px solid #eee; }\n" +
                ".details th { background: #f8f9fa; color: #333; }\n" +
                ".details tr.approved { background: #d4edda; }\n" +
                ".details tr.pending { background: #fff3cd; }\n" +
                ".details tr.rejected { background: #f8d7da; }\n" +
                ".details code { background: #f4f4f4; padding: 2px 6px; border-radius: 4px; }\n" +
                ".recommendations { background: #fff; padding: 20px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }\n" +
                ".recommendations h2 { color: #333; margin: 0 0 15px 0; }\n" +
                ".rejected-item { color: #dc3545; margin: 10px 0; padding: 10px; background: #f8d7da; border-radius: 4px; }\n" +
                ".pending-item { color: #856404; margin: 10px 0; padding: 10px; background: #fff3cd; border-radius: 4px; }\n";
    }

    /**
     * Generates a JSON report.
     *
     * @param result   The audit result
     * @param filename The output filename
     * @return The path to the generated file
     * @throws ReportException If generation fails
     */
    private String generateJsonReport(AuditResult result, String filename) throws ReportException {
        String filepath = outputDirectory + File.separator + filename;
        
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            mapper.writeValue(new File(filepath), result);
            
            logger.info("Generated JSON report: {}", filepath);
            return filepath;
            
        } catch (IOException e) {
            throw new ReportException("Failed to generate JSON report", e);
        }
    }

    /**
     * Generates an Excel report.
     *
     * @param result   The audit result
     * @param filename The output filename
     * @return The path to the generated file
     * @throws ReportException If generation fails
     */
    private String generateExcelReport(AuditResult result, String filename) throws ReportException {
        String filepath = outputDirectory + File.separator + filename;
        
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet summarySheet = workbook.createSheet("摘要");
            Sheet detailsSheet = workbook.createSheet("详情");
            
            createExcelSummary(summarySheet, result, workbook);
            createExcelDetails(detailsSheet, result.getDetails(), workbook);
            
            try (FileOutputStream fos = new FileOutputStream(filepath)) {
                workbook.write(fos);
            }
            
            logger.info("Generated Excel report: {}", filepath);
            return filepath;
            
        } catch (IOException e) {
            throw new ReportException("Failed to generate Excel report", e);
        }
    }

    /**
     * Creates the Excel summary sheet.
     */
    private void createExcelSummary(Sheet sheet, AuditResult result, Workbook workbook) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        CellStyle labelStyle = workbook.createCellStyle();
        labelStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        labelStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        
        int rowNum = 0;
        
        Row titleRow = sheet.createRow(rowNum++);
        titleRow.createCell(0).setCellValue("开源组件审计报告");
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 1));
        
        rowNum++;
        
        Row scanTimeRow = sheet.createRow(rowNum++);
        scanTimeRow.createCell(0).setCellValue("扫描时间");
        scanTimeRow.createCell(1).setCellValue(result.getScanTime().format(dateFormatter));
        
        Row repoRow = sheet.createRow(rowNum++);
        repoRow.createCell(0).setCellValue("仓库地址");
        repoRow.createCell(1).setCellValue(result.getRepository());
        
        Row branchRow = sheet.createRow(rowNum++);
        branchRow.createCell(0).setCellValue("分支");
        branchRow.createCell(1).setCellValue(result.getBranch());
        
        Row commitRow = sheet.createRow(rowNum++);
        commitRow.createCell(0).setCellValue("提交");
        commitRow.createCell(1).setCellValue(result.getCommit());
        
        rowNum++;
        
        AuditSummary summary = result.getSummary();
        Row summaryTitleRow = sheet.createRow(rowNum++);
        summaryTitleRow.createCell(0).setCellValue("审计摘要");
        sheet.addMergedRegion(new CellRangeAddress(rowNum - 1, rowNum - 1, 0, 1));
        
        Row totalRow = sheet.createRow(rowNum++);
        totalRow.createCell(0).setCellValue("总依赖数");
        totalRow.createCell(1).setCellValue(summary.getTotalDependencies());
        
        Row newRow = sheet.createRow(rowNum++);
        newRow.createCell(0).setCellValue("新增依赖");
        newRow.createCell(1).setCellValue(summary.getNewDependencies());
        
        Row approvedRow = sheet.createRow(rowNum++);
        approvedRow.createCell(0).setCellValue("已审批");
        approvedRow.createCell(1).setCellValue(summary.getApprovedDependencies());
        
        Row pendingRow = sheet.createRow(rowNum++);
        pendingRow.createCell(0).setCellValue("待审批");
        pendingRow.createCell(1).setCellValue(summary.getPendingDependencies());
        
        Row rejectedRow = sheet.createRow(rowNum++);
        rejectedRow.createCell(0).setCellValue("已拒绝");
        rejectedRow.createCell(1).setCellValue(summary.getRejectedDependencies());
        
        sheet.setColumnWidth(0, 4000);
        sheet.setColumnWidth(1, 8000);
    }

    /**
     * Creates the Excel details sheet.
     */
    private void createExcelDetails(Sheet sheet, List<AuditDetail> details, Workbook workbook) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"状态", "组件坐标", "版本", "范围", "类型", "说明", "建议"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        int rowNum = 1;
        for (AuditDetail detail : details) {
            if (detail.isNew()) {
                Row row = sheet.createRow(rowNum++);
                
                CellStyle statusStyle = workbook.createCellStyle();
                switch (detail.getStatus()) {
                    case APPROVED:
                        statusStyle.setFillForegroundColor(IndexedColors.LIGHT_GREEN.getIndex());
                        break;
                    case PENDING:
                        statusStyle.setFillForegroundColor(IndexedColors.LIGHT_YELLOW.getIndex());
                        break;
                    case REJECTED:
                        statusStyle.setFillForegroundColor(IndexedColors.LIGHT_ORANGE.getIndex());
                        break;
                }
                statusStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                
                Cell statusCell = row.createCell(0);
                statusCell.setCellValue(detail.getStatusIcon() + " " + detail.getStatus());
                statusCell.setCellStyle(statusStyle);
                
                row.createCell(1).setCellValue(detail.getDependency().getCoordinate());
                row.createCell(2).setCellValue(detail.getDependency().getVersion());
                row.createCell(3).setCellValue(detail.getDependency().getScope());
                row.createCell(4).setCellValue(detail.getDependency().getType());
                row.createCell(5).setCellValue(getDetailDescription(detail));
                row.createCell(6).setCellValue(detail.getRecommendation());
            }
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }

    /**
     * Creates a header cell style.
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        return style;
    }

    /**
     * Gets the status CSS class.
     */
    private String getStatusClass(AuditDetail.AuditStatus status) {
        return status.name().toLowerCase();
    }

    /**
     * Gets a description for the audit detail.
     */
    private String getDetailDescription(AuditDetail detail) {
        if (detail.getStatus() == AuditDetail.AuditStatus.REJECTED) {
            return detail.getMatchedBlacklistReason() != null ? 
                    detail.getMatchedBlacklistReason() : "黑名单组件";
        } else if (detail.getStatus() == AuditDetail.AuditStatus.APPROVED) {
            return "审批单号: " + (detail.getMatchedWhitelistId() != null ? 
                    detail.getMatchedWhitelistId() : "N/A");
        } else {
            return "未报备组件";
        }
    }

    /**
     * Escapes HTML special characters.
     */
    private String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}
