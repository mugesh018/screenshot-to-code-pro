package com.screenshot2code.dto;

import jakarta.validation.constraints.Size;

public final class GenerationDtos {
    private GenerationDtos() {}
    public record GeneratedCode(String html, String css, String javascript, String provider) {}
    public record GenerateOptions(@Size(max=40) String provider, @Size(max=80) String projectName) {}
}
