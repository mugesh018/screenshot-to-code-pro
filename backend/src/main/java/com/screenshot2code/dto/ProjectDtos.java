package com.screenshot2code.dto;

import com.screenshot2code.model.Project;
import java.time.Instant;
import java.util.UUID;

public final class ProjectDtos {
    private ProjectDtos() {}
    public record ProjectResponse(UUID id, String name, String html, String css, String javascript,
                                  String provider, Instant updatedAt) {
        public static ProjectResponse from(Project p) {
            return new ProjectResponse(p.getId(), p.getName(), p.getHtml(), p.getCss(), p.getJavascript(), p.getProvider(), p.getUpdatedAt());
        }
    }
}
