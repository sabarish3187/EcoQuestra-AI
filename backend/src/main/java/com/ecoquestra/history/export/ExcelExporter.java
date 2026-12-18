package com.ecoquestra.history.export;

import com.ecoquestra.report.Report;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;

@Component
public class ExcelExporter {
    public byte[] export(List<Report> reports) throws IOException {
        try (Workbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("History");
            Row header = sheet.createRow(0);
            String[] columns = {"ID", "Category", "Description", "Status", "Priority", "Created", "Resolved"};
            for (int i = 0; i < columns.length; i++) {
                header.createCell(i).setCellValue(columns[i]);
            }
            int rowIndex = 1;
            for (Report report : reports) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(report.getId());
                row.createCell(1).setCellValue(report.getCategory());
                row.createCell(2).setCellValue(report.getDescription() == null ? "" : report.getDescription());
                row.createCell(3).setCellValue(report.getStatus().name());
                row.createCell(4).setCellValue(report.getPriorityLevel() == null ? "" : report.getPriorityLevel());
                row.createCell(5).setCellValue(report.getCreatedAt().toString());
                row.createCell(6).setCellValue(report.getResolvedAt() == null ? "" : report.getResolvedAt().toString());
            }
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(output);
            return output.toByteArray();
        }
    }
}
