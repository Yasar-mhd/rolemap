package app.rolemap.api;

import app.rolemap.api.AnalysisModels.AnalysisReport;
import app.rolemap.api.AnalysisModels.AnalysisRequest;
import app.rolemap.service.RoleAnalysisService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

@RestController
@RequestMapping("/api")
@Validated
public class AnalysisController {
    private final RoleAnalysisService analysisService;

    public AnalysisController(RoleAnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/analyze")
    public AnalysisReport analyze(@Valid @RequestBody AnalysisRequest request) {
        if (request.jobDescription() == null || request.jobDescription().isBlank()) {
            throw new IllegalArgumentException("Paste a job description to analyze this role.");
        }
        if (request.jobDescription().length() > 20_000) {
            throw new IllegalArgumentException("Job descriptions must be under 20,000 characters.");
        }
        if (request.resumeText() != null && request.resumeText().length() > 40_000) {
            throw new IllegalArgumentException("Resume text must be under 40,000 characters.");
        }
        return analysisService.analyze(request);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "app", "RoleMap");
    }
}

@RestControllerAdvice
class ApiErrorHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String, String> handleBadRequest(IllegalArgumentException exception) {
        return Map.of("error", exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    Map<String, String> handleValidation(MethodArgumentNotValidException exception) {
        return Map.of("error", "Please check the information and try again.");
    }
}
