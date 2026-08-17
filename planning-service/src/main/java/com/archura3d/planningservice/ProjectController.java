package com.archura3d.planningservice;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    @Autowired
    private HouseProjectRepository repository;

    @PostMapping
    public ResponseEntity<HouseProject> createProject(@RequestBody HouseProject project) {
        // Associate the project with the user extracted from the JWT token
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        project.setUserId(username);
        HouseProject saved = repository.save(project);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping
    public ResponseEntity<List<HouseProject>> getUserProjects() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        List<HouseProject> projects = repository.findByUserId(username);
        return ResponseEntity.ok(projects);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProjectById(@PathVariable("id") Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return repository.findById(id)
                .map(project -> {
                    // Prevent users from accessing other users' projects
                    if (!project.getUserId().equals(username)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied!");
                    }
                    return ResponseEntity.ok(project);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Project not found!"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProject(@PathVariable("id") Long id) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return repository.findById(id)
                .map(project -> {
                    if (!project.getUserId().equals(username)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Access denied!");
                    }
                    repository.delete(project);
                    return ResponseEntity.ok("Project deleted successfully!");
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body("Project not found!"));
    }
}
