package com.ecoquestra.history;

import com.ecoquestra.common.BadRequestException;
import com.ecoquestra.history.dto.HistoryResponse;
import com.ecoquestra.history.export.ExcelExporter;
import com.ecoquestra.history.export.PdfExporter;
import com.ecoquestra.history.export.WordExporter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class HistoryController {
    private final HistoryService historyService;
    private final ExcelExporter excelExporter;
    private final PdfExporter pdfExporter;
    private final WordExporter wordExporter;

    @GetMapping
    public List<HistoryResponse> history(@RequestParam String month) {
        return historyService.getHistory(month);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestParam String month,
                                         @RequestParam String format) throws Exception {
        byte[] content;
        MediaType mediaType;
        String filename;
        switch (format.toLowerCase()) {
            case "xlsx" -> {
                content = excelExporter.export(historyService.getHistoryReports(month));
                mediaType = MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
                filename = "ecoquestra-history-" + month + ".xlsx";
            }
            case "pdf" -> {
                content = pdfExporter.export(historyService.getHistoryReports(month));
                mediaType = MediaType.APPLICATION_PDF;
                filename = "ecoquestra-history-" + month + ".pdf";
            }
            case "docx" -> {
                content = wordExporter.export(historyService.getHistoryReports(month));
                mediaType = MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
                filename = "ecoquestra-history-" + month + ".docx";
            }
            default -> throw new BadRequestException("format must be xlsx, pdf, or docx");
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(mediaType)
                .body(content);
    }
}
