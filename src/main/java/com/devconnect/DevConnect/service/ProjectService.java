
package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;

import java.util.List;

public interface ProjectService {

    // Get all projects
    List<ProjectResponse> getAllProjects();

    // Get project by ID
    ProjectResponse getProjectById(Long id);

    // Search projects by skill
    List<ProjectResponse> getProjectsBySkill(String skill);

    // Get projects associated with a developer
    List<ProjectResponse> getProjectsByDeveloperId(Long developerId);

    // Create a new project
    ProjectResponse createProject(CreateProjectRequest request);

    // Replace all project details (PUT)
    ProjectResponse replaceProject(Long id, UpdateProjectRequest request);

    // Update selected project details (PATCH)
    ProjectResponse updateProject(Long id, PatchProjectRequest request);
}