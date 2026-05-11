package com.nj.ilsa.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for log summarization response containing root cause and suggested fix
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogSummaryResponse {
    private String rootCause;
    private String suggestedFix;
    private String summary;
}

