package com.screenshot2code.repository;

import com.screenshot2code.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
    List<Project> findAllByOwnerIdOrderByUpdatedAtDesc(UUID ownerId);
    Optional<Project> findByIdAndOwnerId(UUID id, UUID ownerId);
}
