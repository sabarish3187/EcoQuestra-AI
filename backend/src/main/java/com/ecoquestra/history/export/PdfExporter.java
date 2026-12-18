package com.ecoquestra.history.export;

import com.ecoquestra.report.Report;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.List;

@Component
public class PdfExporter {
    public byte[] export(List<Report> reports) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Document document = new Document();
        PdfWriter.getInstance(document, output);
        document.open();
        document.add(new Paragraph("EcoQuestra Report History"));
        for (Report report : reports) {
            document.add(new Paragraph(
                    "#" + report.getId() + " | " + report.getCategory() + " | "
                            + report.getStatus() + " | " + report.getPriorityLevel()));
        }
        document.close();
        return output.toByteArray();
    }
}
