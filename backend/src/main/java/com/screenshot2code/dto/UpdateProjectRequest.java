package com.screenshot2code.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProjectRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank String html,
        @NotBlank String css,
        @Size(max = 200_000) String javascript) {}
