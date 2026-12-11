package com.recruitflow.resume.service;

import com.recruitflow.candidate.entity.Candidate;
import com.recruitflow.candidate.repository.CandidateRepository;
import com.recruitflow.resume.entity.Resume;
import com.recruitflow.resume.repository.ResumeRepository;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.UUID;

@Service
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final CandidateRepository candidateRepository;

    @Value("${recruitflow.resume.storage-dir:uploads/resumes}")
    private String storageDirectory;

    public ResumeService(
            ResumeRepository resumeRepository,
            CandidateRepository candidateRepository) {
        this.resumeRepository = resumeRepository;
        this.candidateRepository = candidateRepository;
    }

    public Resume uploadResume(Long candidateId, MultipartFile file)
            throws IOException {

        Candidate candidate = candidateRepository.findById(candidateId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Candidate not found"));

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Resume file is empty");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null) {
            throw new IllegalArgumentException("Invalid filename");
        }

        String extension = originalName.substring(
                originalName.lastIndexOf(".") + 1
        ).toLowerCase();

        if (!extension.equals("pdf") && !extension.equals("docx")) {
            throw new IllegalArgumentException(
                    "Only PDF and DOCX files are supported"
            );
        }

        Path directory = Paths.get(storageDirectory);
        Files.createDirectories(directory);

        String storedName = UUID.randomUUID() + "." + extension;
        Path filePath = directory.resolve(storedName);

        Files.copy(file.getInputStream(), filePath);

        String extractedText;

        if (extension.equals("pdf")) {
            extractedText = extractPdfText(filePath);
        } else {
            extractedText = extractDocxText(filePath);
        }

        Resume resume = new Resume();
        resume.setCandidate(candidate);
        resume.setOriginalFileName(originalName);
        resume.setFilePath(filePath.toString());
        resume.setFileType(extension.toUpperCase());
        resume.setExtractedText(extractedText);

        return resumeRepository.save(resume);
    }

    private String extractPdfText(Path filePath) throws IOException {

        try (var document = Loader.loadPDF(filePath.toFile())) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private String extractDocxText(Path filePath) throws IOException {

        try (InputStream input = Files.newInputStream(filePath);
             XWPFDocument document = new XWPFDocument(input)) {

            return document.getParagraphs()
                    .stream()
                    .map(paragraph -> paragraph.getText())
                    .reduce("", (a, b) -> a + b + "\n");
        }
    }
}
