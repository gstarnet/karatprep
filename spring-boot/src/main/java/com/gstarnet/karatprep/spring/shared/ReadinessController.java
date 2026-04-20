package com.gstarnet.karatprep.spring.shared;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@Tag(
        name = "Readiness",
        description = """
                Lightweight service readiness example.
                Technical representation: documents a simple readiness URL separately from Spring Boot actuator health so the
                interview can discuss operational contracts without adding infrastructure.
                """)
public class ReadinessController {

    @GetMapping("/ready")
    @Operation(
            summary = "GET /ready - lightweight readiness signal",
            description = """
                    Request URL: GET /ready

                    Problem:
                    Backend services need a quick way to communicate whether they are ready to receive traffic.

                    Implemented solution:
                    This focused example returns a stable readiness payload without introducing Kubernetes or external
                    infrastructure. In production, this would usually include dependency checks or delegate to actuator probes.
                    """,
            responses = @ApiResponse(responseCode = "200", description = "Service is ready",
                    content = @Content(
                            schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"status\":\"ready\"}"))))
    Map<String, String> ready() {
        return Map.of("status", "ready");
    }
}
