package com.competitor.analysis.backend.health;

import com.competitor.analysis.backend.common.api.Result;
import com.competitor.analysis.backend.common.web.RequestIds;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Health")
@RestController
@RequestMapping("/api")
public class HealthController {

    @Operation(summary = "Backend health check")
    @GetMapping("/health")
    public Result<HealthResponse> health(HttpServletRequest request) {
        HealthResponse response = new HealthResponse(
                "UP",
                "competitor-analysis-backend",
                Instant.now()
        );
        return Result.ok(RequestIds.current(request), response);
    }
}
