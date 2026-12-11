package app.rolemap.api;

import java.util.List;
import java.util.Map;

public final class AnalysisModels {
    private AnalysisModels() {}

    public record AnalysisRequest(
            String jobTitle,
            String jobDescription,
            String resumeText,
            Map<String, String> selfAssessment) {}

    public record ResourceLink(
            String title,
            String provider,
            String url,
            String format,
            String level,
            String accessNote) {}

    public record RequirementResult(
            String skill,
            String importance,
            String status,
            String statusLabel,
            double weight,
            String evidence,
            String explanation,
            String selfAssessment,
            List<ResourceLink> resources) {}

    public record LearningStep(
            int order,
            String skill,
            String objective,
            String practice,
            String milestone,
            String estimatedTime,
            List<ResourceLink> resources) {}

    public record AnalysisReport(
            String id,
            String roleTitle,
            boolean resumeProvided,
            Integer score,
            String scoreLabel,
            String scoreMeaning,
            String catalogCoverage,
            String coverageNote,
            int mustHaveCount,
            int preferredCount,
            List<RequirementResult> requirements,
            List<LearningStep> learningPlan,
            List<String> notes) {}
}
