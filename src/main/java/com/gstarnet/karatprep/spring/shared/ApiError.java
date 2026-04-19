package com.gstarnet.karatprep.spring.shared;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Schema(description = "Consistent error response returned by the global exception handler.")
public record ApiError(Instant timestamp, int status, String message, List<String> details) {
}
