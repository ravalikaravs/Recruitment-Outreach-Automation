package com.recruitflow.resume.service;

import org.apache.poi.xwpf.usermodel.*;
import org.docx4j.Docx4J;
import org.docx4j.openpackaging.packages.WordprocessingMLPackage;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class ResumeDocumentService {

    public Path generateDocx(String resumeText) throws IOException {

        Path directory = Path.of("scratch");
        Files.createDirectories(directory);

        Path filePath = directory.resolve(
                "customized-resume-" + UUID.randomUUID() + ".docx"
        );

        try (XWPFDocument document = new XWPFDocument()) {

            for (String line : resumeText.split("\\R")) {

                XWPFParagraph paragraph = document.createParagraph();

                XWPFRun run = paragraph.createRun();
                run.setText(line);
                run.setFontFamily("Arial");
                run.setFontSize(10);
            }

            try (var output = Files.newOutputStream(filePath)) {
                document.write(output);
            }
        }

        return filePath;
    }

    public Path convertDocxToPdf(Path docxPath) throws Exception {

        WordprocessingMLPackage wordDocument =
                WordprocessingMLPackage.load(docxPath.toFile());

        String pdfFileName = docxPath.getFileName()
                .toString()
                .replace(".docx", ".pdf");

        Path pdfPath = docxPath.resolveSibling(pdfFileName);

        try (OutputStream outputStream = Files.newOutputStream(pdfPath)) {
            Docx4J.toPDF(wordDocument, outputStream);
        }

        return pdfPath;
    }
}