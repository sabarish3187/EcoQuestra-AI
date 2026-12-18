package com.ecoquestra.history.export;

import com.ecoquestra.report.Report;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Component
public class WordExporter {
    public byte[] export(List<Report> reports) throws Exception {
        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            XWPFParagraph title = document.createParagraph();
            title.createRun().setText("EcoQuestra Report History");
            for (Report report : reports) {
                XWPFParagraph paragraph = document.createParagraph();
                paragraph.createRun().setText(
                        "#" + report.getId() + " | " + report.getCategory() + " | "
                                + report.getStatus() + " | " + report.getPriorityLevel());
            }
            document.write(output);
            return output.toByteArray();
        }
    }
}
