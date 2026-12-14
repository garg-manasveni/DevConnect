
package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.project.CreateProjectRequest;
import com.devconnect.DevConnect.dto.project.UpdateProjectRequest;
import com.devconnect.DevConnect.dto.project.PatchProjectRequest;
import com.devconnect.DevConnect.dto.project.ProjectResponse;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Project;
import com.devconnect.DevConnect.model.ProjectMember;
import com.devconnect.DevConnect.model.ProjectMemberRole;
import com.devconnect.DevConnect.model.Skill;

import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.ProjectRepository;
import com.devconnect.DevConnect.repository.ProjectMemberRepository;
import com.devconnect.DevConnect.repository.SkillRepository;

import com.devconnect.DevConnect.service.ProjectService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;
    private final ProjectMemberRepository projectMemberRepository;

    public ProjectServiceImpl(
            ProjectRepository projectRepository,
            DeveloperRepository developerRepository,
            SkillRepository skillRepository,
            ProjectMemberRepository projectMemberRepository) {

        this.projectRepository = projectRepository;
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
        this.projectMemberRepository = projectMemberRepository;
    }

    // GET all projects
    @Override
    public List<ProjectResponse> getAllProjects() {
        return projectRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET project by ID
    @Override
    public ProjectResponse getProjectById(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with ID: " + id));

        return convertToResponse(project);
    }

    // Search projects by skill
    @Override
    public List<ProjectResponse> getProjectsBySkill(String skill) {

        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Skill cannot be empty");
        }

        return projectRepository.findProjectsBySkill(skill.trim())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get projects owned by or joined by a developer
    @Override
    public List<ProjectResponse> getProjectsByDeveloperId(Long developerId) {

        if (!developerRepository.existsById(developerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Developer not found with ID: " + developerId);
        }

        return projectRepository.findProjectsByDeveloperId(developerId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // CREATE project
    @Override
    public ProjectResponse createProject(CreateProjectRequest request) {

        Project project = new Project();

        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills());
        project.setGitHubUrl(request.getGitHubUrl());

        // Set project owner
        Developer owner = getDeveloper(request.getOwnerId());
        project.setProjectOwner(owner);

        // Resolve tech stack
        project.setTechStack(resolveTechStack(request.getTechStack()));

        // Save first to generate project ID
        Project savedProject = projectRepository.save(project);

        // Add project members
        replaceMembers(savedProject, request.getMemberIds(), false);

        savedProject = projectRepository.save(savedProject);

        return convertToResponse(savedProject);
    }

    // PUT - Replace all project details
    @Override
    public ProjectResponse replaceProject(
            Long id,
            UpdateProjectRequest request) {

        Project project = getProject(id);

        project.setProjectTitle(request.getProjectTitle());
        project.setProjectDescription(request.getProjectDescription());
        project.setSkills(request.getSkills());
        project.setGitHubUrl(request.getGitHubUrl());

        // Replace owner
        Developer owner = getDeveloper(request.getOwnerId());
        project.setProjectOwner(owner);

        // Replace tech stack
        project.setTechStack(resolveTechStack(request.getTechStack()));

        // Replace all members
        replaceMembers(project, request.getMemberIds(), true);

        return convertToResponse(projectRepository.save(project));
    }

    // PATCH - Update only provided fields
    @Override
    public ProjectResponse updateProject(
            Long id,
            PatchProjectRequest request) {

        Project project = getProject(id);

        if (request.getProjectTitle() != null) {
            project.setProjectTitle(request.getProjectTitle());
        }

        if (request.getProjectDescription() != null) {
            project.setProjectDescription(
                    request.getProjectDescription());
        }

        if (request.getSkills() != null) {
            project.setSkills(request.getSkills());
        }

        if (request.getGitHubUrl() != null) {
            project.setGitHubUrl(request.getGitHubUrl());
        }

        if (request.getOwnerId() != null) {
            Developer owner = getDeveloper(request.getOwnerId());
            project.setProjectOwner(owner);
        }

        if (request.getTechStack() != null) {
            project.setTechStack(
                    resolveTechStack(request.getTechStack()));
        }

        if (request.getMemberIds() != null) {
            replaceMembers(project, request.getMemberIds(), true);
        }

        return convertToResponse(projectRepository.save(project));
    }

    // Find project or throw 404
    private Project getProject(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found with ID: " + id));
    }

    // Find developer or throw 404
    private Developer getDeveloper(Long id) {

        if (id == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Owner ID is required");
        }

        return developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with ID: " + id));
    }

    // Resolve tech-stack names to Skill entities
    private List<Skill> resolveTechStack(List<String> names) {

        List<Skill> result = new ArrayList<>();

        if (names == null) {
            return result;
        }

        Set<String> uniqueNames = new LinkedHashSet<>();

        for (String name : names) {
            if (name != null && !name.isBlank()) {
                uniqueNames.add(name.trim());
            }
        }

        for (String name : uniqueNames) {

            Skill skill = skillRepository
                    .findByNameIgnoreCase(name)
                    .orElseGet(() -> {
                        Skill newSkill = new Skill();
                        newSkill.setName(name);
                        return skillRepository.save(newSkill);
                    });

            result.add(skill);
        }

        return result;
    }

    // Add or replace project members

    private void replaceMembers(
            Project project,
            List<Long> memberIds,
            boolean deleteExisting) {

        // Get the memberships that already exist in the database.
        List<ProjectMember> existingMembers = projectMemberRepository.findByProject_ProjectId(
                project.getProjectId());

        Set<Long> requestedIds = new LinkedHashSet<>(
                memberIds == null ? Collections.emptyList() : memberIds);

        Set<Long> existingIds = new HashSet<>();

        // Remove only memberships that are no longer requested.
        for (ProjectMember oldMember : existingMembers) {

            Long oldDeveloperId = oldMember.getDeveloper().getId();

            if (requestedIds.contains(oldDeveloperId)) {
                existingIds.add(oldDeveloperId);
            } else {
                oldMember.getDeveloper()
                        .getJoinedProjects()
                        .remove(oldMember);

                project.getMembers().remove(oldMember);

                projectMemberRepository.delete(oldMember);
            }
        }

        // Ensure deletions happen before new memberships are inserted.
        projectMemberRepository.flush();

        // Add only genuinely new memberships.
        for (Long memberId : requestedIds) {

            if (existingIds.contains(memberId)) {
                continue;
            }

            Developer developer = getDeveloper(memberId);

            ProjectMember membership = new ProjectMember();
            membership.setProject(project);
            membership.setDeveloper(developer);

            if (project.getProjectOwner().getId().equals(memberId)) {
                membership.setRole(ProjectMemberRole.ADMIN);
            } else {
                membership.setRole(ProjectMemberRole.MEMBER);
            }

            project.getMembers().add(membership);
            developer.getJoinedProjects().add(membership);
        }
    }

    // Convert Project entity into ProjectResponse DTO
    private ProjectResponse convertToResponse(Project project) {

        ProjectResponse response = new ProjectResponse();

        response.setProjectId(project.getProjectId());
        response.setProjectTitle(project.getProjectTitle());
        response.setProjectDescription(
                project.getProjectDescription());

        response.setSkills(
                project.getSkills() == null
                        ? new ArrayList<>()
                        : new ArrayList<>(project.getSkills()));

        response.setOwnerId(project.getProjectOwner().getId());
        response.setOwnerName(project.getProjectOwner().getName());

        response.setTechStack(
                project.getTechStack()
                        .stream()
                        .map(Skill::getName)
                        .collect(Collectors.toList()));

        response.setGitHubUrl(project.getGitHubUrl());

        response.setMemberIds(
                project.getMembers()
                        .stream()
                        .map(member -> member.getDeveloper().getId())
                        .distinct()
                        .collect(Collectors.toList()));

        response.setProjectCreatedAt(project.getProjectCreatedAt());

        return response;
    }
}