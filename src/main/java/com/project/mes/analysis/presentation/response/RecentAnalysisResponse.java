package com.project.mes.analysis.presentation.response;

import java.time.LocalDateTime;

public record RecentAnalysisResponse(LocalDateTime analyzedAt, AnalysisResponse result) {
}
