package com.screenshot2code.controller;

import com.screenshot2code.dto.ProjectDtos.ProjectResponse;
import com.screenshot2code.service.GenerationService;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/generate")
public class GenerationController {

    private final GenerationService service;

    public GenerationController(GenerationService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProjectResponse generate(
            Authentication auth,
            @RequestPart("screenshot") MultipartFile screenshot,
            @RequestParam(required = false) String provider,
            @RequestParam(required = false) String projectName) {

        return service.generate(
                auth.getName(),
                screenshot,
                provider,
                projectName
        );
    }
}