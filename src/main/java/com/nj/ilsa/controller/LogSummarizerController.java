package com.nj.ilsa.controller;

import com.nj.ilsa.dto.LogSummaryResponse;
import com.nj.ilsa.service.LogSummarizerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * REST Controller for log summarization endpoints
 */
@Slf4j
@RestController
@RequestMapping("/api/logs")
public class LogSummarizerController {
    private final LogSummarizerService logSummarizerService;

    public LogSummarizerController(LogSummarizerService logSummarizerService) {
        this.logSummarizerService = logSummarizerService;
    }

    /**
     * Endpoint to analyze and summarize logs from a file
     *
     * @param file the log file to analyze
     * @return LogSummaryResponse containing root cause and suggested fix
     */
    @PostMapping("/summarize")
    public ResponseEntity<LogSummaryResponse> summarizeLogs(@RequestParam("file") MultipartFile file) {
        log.info("Received log file for summarization: {}", file.getOriginalFilename());

        try {
            // Validate file
            if (file.isEmpty()) {
                log.warn("Received empty file");
                return ResponseEntity.badRequest().build();
            }

            // Read file content
            String logContent = readFileContent(file);
            log.debug("Read {} bytes from log file", logContent.length());

            // Summarize logs
            LogSummaryResponse summary = logSummarizerService.summarizeLogs(logContent);

            log.info("Successfully summarized logs");
            return ResponseEntity.ok(summary);

        } catch (IOException e) {
            log.error("Error reading log file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (RuntimeException e) {
            log.error("Error summarizing logs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Alternative endpoint to analyze logs provided as raw text
     *
     * @param logContent the raw log content as request body
     * @return LogSummaryResponse containing root cause and suggested fix
     */
    @PostMapping("/summarize-text")
    public ResponseEntity<LogSummaryResponse> summarizeLogsText(@RequestParam String logContent) {
        log.info("Received log content for summarization");

        try {
            if (logContent == null || logContent.isEmpty()) {
                log.warn("Received empty log content");
                return ResponseEntity.badRequest().build();
            }

            // Summarize logs
            LogSummaryResponse summary = logSummarizerService.summarizeLogs(logContent);

            log.info("Successfully summarized logs");
            return ResponseEntity.ok(summary);

        } catch (RuntimeException e) {
            log.error("Error summarizing logs", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Reads content from MultipartFile
     */
    private String readFileContent(MultipartFile file) throws IOException {
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }
}

