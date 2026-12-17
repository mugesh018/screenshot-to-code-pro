package com.screenshot2code.service;

import com.screenshot2code.dto.ProjectDtos.ProjectResponse;
import com.screenshot2code.dto.UpdateProjectRequest;
import com.screenshot2code.exception.ApiException;
import com.screenshot2code.model.AppUser;
import com.screenshot2code.model.Project;
import com.screenshot2code.repository.AppUserRepository;
import com.screenshot2code.repository.ProjectRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Handles project-related business logic.
 *
 * The service keeps controller classes lightweight by handling:
 * - Project retrieval
 * - Project creation
 * - Project updates
 * - Project deletion
 * - User ownership validation
 */
@Service
public class ProjectService {

    private final ProjectRepository projects;
    private final AppUserRepository users;

    public ProjectService(
            ProjectRepository projects,
            AppUserRepository users) {

        this.projects = projects;
        this.users = users;
    }

    /**
     * Returns all projects belonging to the authenticated user,
     * ordered by most recently updated.
     */
    public List<ProjectResponse> list(String email) {

        AppUser owner = user(email);

        return projects
                .findAllByOwnerIdOrderByUpdatedAtDesc(owner.getId())
                .stream()
                .map(ProjectResponse::from)
                .toList();
    }

    /**
     * Retrieves one project belonging to the authenticated user.
     */
    public ProjectResponse get(String email, UUID id) {
        return ProjectResponse.from(find(email, id));
    }

    /**
     * Deletes a project after verifying ownership.
     */
    public void delete(String email, UUID id) {
        projects.delete(find(email, id));
    }

    /**
     * Updates an existing project.
     */
    public ProjectResponse update(
            String email,
            UUID id,
            UpdateProjectRequest request) {

        Project project = find(email, id);

        project.setName(request.name().trim());
        project.setHtml(request.html());
        project.setCss(request.css());

        project.setJavascript(
                request.javascript() == null
                        ? ""
                        : request.javascript()
        );

        project.touch();

        return ProjectResponse.from(projects.save(project));
    }

    /**
     * Creates and saves a new generated project.
     */
    public Project save(
            String email,
            String name,
            String html,
            String css,
            String javascript,
            String provider,
            String mimeType) {

        Project project = new Project();

        project.setOwner(user(email));
        project.setName(name);
        project.setHtml(html);
        project.setCss(css);
        project.setJavascript(javascript);
        project.setProvider(provider);
        project.setScreenshotMimeType(mimeType);

        return projects.save(project);
    }

    /**
     * Finds a project while ensuring it belongs to the authenticated user.
     *
     * This prevents one user from accessing another user's projects.
     */
    private Project find(String email, UUID id) {

        AppUser owner = user(email);

        return projects
                .findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() ->
                        new ApiException(
                                HttpStatus.NOT_FOUND,
                                "Project not found."
                        )
                );
    }

    /**
     * Finds a user by email.
     */
    private AppUser user(String email) {

        return users
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new ApiException(
                                HttpStatus.UNAUTHORIZED,
                                "User account not found."
                        )
                );
    }
}