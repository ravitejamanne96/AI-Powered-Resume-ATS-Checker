package com.resume.ats.check.controller;

import com.resume.ats.check.models.Analysis;
import com.resume.ats.check.models.Resume;
import com.resume.ats.check.models.User;
import com.resume.ats.check.repositories.AnalysisRepository;
import com.resume.ats.check.repositories.ResumeRepository;
import com.resume.ats.check.repositories.UserRepository;
import com.resume.ats.check.utils.FileTextExtractor;
import com.resume.ats.check.utils.KeywordMatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AtsCheckerController {

    private static final String[] SUPPORTED_FORMATS = {".pdf", ".doc", ".docx", ".txt", ".odt", ".rtf"};
    private static final String UPLOAD_DIR = "./uploads/";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ResumeRepository resumeRepository;

    @Autowired
    private AnalysisRepository analysisRepository;

    @PostMapping("/analyze")
    public ResponseEntity<Map<String, Object>> analyzeResumeAndJD(
            @RequestParam("resume") MultipartFile resumeFile,
            @RequestParam(value = "jobDescription", required = false) MultipartFile jdFile,
            @RequestParam(value = "jobDescriptionText", required = false) String jdText,
            @RequestParam("userId") Long userId) {

        try {
            // Validate resume
            if (resumeFile == null || !isValidFormat(resumeFile.getOriginalFilename())) {
                throw new IllegalArgumentException(
                        "Invalid resume format. Supported formats: PDF, DOC, DOCX, TXT, ODT, RTF.");
            }

            // Validate JD file if provided
            if (jdFile != null && !isValidFormat(jdFile.getOriginalFilename())) {
                throw new IllegalArgumentException(
                        "Invalid JD format. Supported formats: PDF, DOC, DOCX, TXT, ODT, RTF.");
            }

            // Extract text
            String resumeText = FileTextExtractor.extractText(resumeFile);
            String jobDescriptionText = jdFile != null ? FileTextExtractor.extractText(jdFile) : jdText;

            if (jobDescriptionText == null || jobDescriptionText.isEmpty()) {
                throw new IllegalArgumentException("Job description is required as a file or plain text.");
            }

            // Find the user
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

            // Create uploads directory if not exists
            File uploadDir = new File(UPLOAD_DIR);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            // Save resume file to disk
            String savedFilePath = UPLOAD_DIR + System.currentTimeMillis() + "_" + resumeFile.getOriginalFilename();
            File savedFile = new File(savedFilePath);
            resumeFile.transferTo(savedFile);

            // Save resume info to DB
            Resume resume = new Resume();
            resume.setFileName(resumeFile.getOriginalFilename());
            resume.setFilePath(savedFilePath);
            resume.setUploadDate(LocalDateTime.now());
            resume.setUser(user);
            resume = resumeRepository.save(resume);

            // Perform keyword matching
            Map<String, Object> result = KeywordMatcher.calculateMatch(resumeText, jobDescriptionText);

            // Save analysis to DB
            Analysis analysis = new Analysis();
            analysis.setJobDescription(jobDescriptionText);
            analysis.setMatchPercentage((double) result.get("matchPercentage"));
            analysis.setMissingKeywords((String) result.get("missingKeywords"));
            analysis.setResume(resume);
            analysisRepository.save(analysis);

            return ResponseEntity.ok(result);

        } catch (IOException e) {
            throw new RuntimeException("Failed to save files: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error processing files: " + e.getMessage(), e);
        }
    }

    private boolean isValidFormat(String fileName) {
        if (fileName == null) return false;
        for (String format : SUPPORTED_FORMATS) {
            if (fileName.toLowerCase().endsWith(format)) return true;
        }
        return false;
    }

    @GetMapping("/{path:[^\\.]*}")
    public String redirect() {
        return "forward:/index.html";
    }
}
