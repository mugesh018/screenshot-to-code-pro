package com.screenshot2code.controller;

import com.screenshot2code.dto.ProjectDtos.ProjectResponse;
import com.screenshot2code.dto.UpdateProjectRequest;
import com.screenshot2code.model.Project;
import com.screenshot2code.repository.AppUserRepository;
import com.screenshot2code.repository.ProjectRepository;
import com.screenshot2code.service.ProjectService;
import com.screenshot2code.service.ZipService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projects;
    private final ProjectRepository repo;
    private final AppUserRepository users;
    private final ZipService zip;

    public ProjectController(
            ProjectService projects,
            ProjectRepository repo,
            AppUserRepository users,
            ZipService zip) {
        this.projects = projects;
        this.repo = repo;
        this.users = users;
        this.zip = zip;
    }

    @GetMapping
    public List<ProjectResponse> list(Authentication auth) {
        return projects.list(auth.getName());
    }

    @GetMapping("/{id}")
    public ProjectResponse get(
            Authentication auth,
            @PathVariable UUID id) {

        return projects.get(auth.getName(), id);
    }

    @PutMapping("/{id}")
    public ProjectResponse update(
            Authentication auth,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProjectRequest request) {

        return projects.update(auth.getName(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            Authentication auth,
            @PathVariable UUID id) {

        projects.delete(auth.getName(), id);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> download(
            Authentication auth,
            @PathVariable UUID id) throws Exception {

        Project project = repo.findByIdAndOwnerId(
                id,
                users.findByEmailIgnoreCase(auth.getName())
                        .orElseThrow()
                        .getId()
        ).orElseThrow();

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"screenshot-project.zip\""
                )
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(zip.create(project));
    }
}