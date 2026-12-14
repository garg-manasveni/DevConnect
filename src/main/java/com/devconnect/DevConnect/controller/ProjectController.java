
package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;

import com.devconnect.DevConnect.service.ProjectService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    // GET all projects
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getAllProjects() {

        List<ProjectResponse> projects =
                projectService.getAllProjects();

        return ResponseEntity.ok(projects);
    }

    // GET project by ID
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProjectById(
            @PathVariable Long projectId) {

        ProjectResponse project =
                projectService.getProjectById(projectId);

        return ResponseEntity.ok(project);
    }

    // SEARCH projects by skill
    @GetMapping("/search")
    public ResponseEntity<List<ProjectResponse>> getProjectsBySkill(
            @RequestParam String skill) {

        List<ProjectResponse> projects =
                projectService.getProjectsBySkill(skill);

        return ResponseEntity.ok(projects);
    }

    // GET projects by developer ID
    @GetMapping("/developer/{developerId}")
    public ResponseEntity<List<ProjectResponse>> getProjectsByDeveloperId(
            @PathVariable Long developerId) {

        List<ProjectResponse> projects =
                projectService.getProjectsByDeveloperId(developerId);

        return ResponseEntity.ok(projects);
    }

    // CREATE project
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @RequestBody CreateProjectRequest request) {

        ProjectResponse newProject =
                projectService.createProject(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(newProject);
    }

    // PUT - Replace project
    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> replaceProject(
            @PathVariable Long projectId,
            @RequestBody UpdateProjectRequest request) {

        ProjectResponse updatedProject =
                projectService.replaceProject(projectId, request);

        return ResponseEntity.ok(updatedProject);
    }

    // PATCH - Partially update project
    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @RequestBody PatchProjectRequest request) {

        ProjectResponse updatedProject =
                projectService.updateProject(projectId, request);

        return ResponseEntity.ok(updatedProject);
    }
}