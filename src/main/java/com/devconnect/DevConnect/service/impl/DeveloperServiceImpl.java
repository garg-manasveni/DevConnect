
package com.devconnect.DevConnect.service.impl;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;

import com.devconnect.DevConnect.model.Developer;
import com.devconnect.DevConnect.model.Skill;

import com.devconnect.DevConnect.repository.DeveloperRepository;
import com.devconnect.DevConnect.repository.SkillRepository;

import com.devconnect.DevConnect.service.DeveloperService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DeveloperServiceImpl implements DeveloperService {

    private final DeveloperRepository developerRepository;
    private final SkillRepository skillRepository;

    public DeveloperServiceImpl(
            DeveloperRepository developerRepository,
            SkillRepository skillRepository) {
        this.developerRepository = developerRepository;
        this.skillRepository = skillRepository;
    }

    // Get all developers
    @Override
    public List<DeveloperResponse> getAllDevelopers() {

        return developerRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get developer by ID
    @Override
    public DeveloperResponse getDeveloperById(Long id) {

        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with ID: " + id));

        return convertToResponse(developer);
    }

    // Search developers by skill
    @Override
    public List<DeveloperResponse> getDeveloperBySkill(String skill) {

        if (skill == null || skill.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Skill cannot be empty");
        }

        return developerRepository.findDistinctBySkills_NameIgnoreCase(skill.trim())
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Create developer
    @Override
    public DeveloperResponse createDeveloper(
            CreateDeveloperRequest request) {

        checkDuplicateDetails(
                request.getEmail(),
                request.getPhoneNumber(),
                null);

        Developer developer = new Developer();

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGithubInURL(request.getGithubInURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        developer.setSkills(resolveSkills(request.getSkills()));

        Developer savedDeveloper = developerRepository.save(developer);

        return convertToResponse(savedDeveloper);
    }

    // Replace developer details (PUT)
    @Override
    public DeveloperResponse replaceDeveloper(
            Long id,
            UpdateDeveloperRequest request) {

        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with ID: " + id));

        checkDuplicateDetails(
                request.getEmail(),
                request.getPhoneNumber(),
                id);

        developer.setName(request.getName());
        developer.setEmail(request.getEmail());
        developer.setPhoneNumber(request.getPhoneNumber());
        developer.setBio(request.getBio());
        developer.setCity(request.getCity());
        developer.setLinkedInURL(request.getLinkedInURL());
        developer.setGithubInURL(request.getGithubInURL());
        developer.setYearsOfExperience(request.getYearsOfExperience());

        developer.setSkills(resolveSkills(request.getSkills()));

        Developer updatedDeveloper = developerRepository.save(developer);

        return convertToResponse(updatedDeveloper);
    }

    // Partially update developer details (PATCH)
    @Override
    public DeveloperResponse updateDeveloper(
            Long id,
            PatchDeveloperRequest request) {

        Developer developer = developerRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Developer not found with ID: " + id));

        if (request.getEmail() != null) {
            checkDuplicateDetails(
                    request.getEmail(),
                    null,
                    id);
            developer.setEmail(request.getEmail());
        }

        if (request.getPhoneNumber() != null) {
            checkDuplicateDetails(
                    null,
                    request.getPhoneNumber(),
                    id);
            developer.setPhoneNumber(request.getPhoneNumber());
        }

        if (request.getName() != null) {
            developer.setName(request.getName());
        }

        if (request.getBio() != null) {
            developer.setBio(request.getBio());
        }

        if (request.getCity() != null) {
            developer.setCity(request.getCity());
        }

        if (request.getLinkedInURL() != null) {
            developer.setLinkedInURL(request.getLinkedInURL());
        }

        if (request.getGithubInURL() != null) {
            developer.setGithubInURL(request.getGithubInURL());
        }

        if (request.getYearsOfExperience() != null) {
            developer.setYearsOfExperience(
                    request.getYearsOfExperience());
        }

        if (request.getSkills() != null) {
            developer.setSkills(resolveSkills(request.getSkills()));
        }

        Developer updatedDeveloper = developerRepository.save(developer);

        return convertToResponse(updatedDeveloper);
    }

    // Check duplicate email and phone number
    private void checkDuplicateDetails(
            String email,
            String phoneNumber,
            Long currentDeveloperId) {

        if (email != null) {

            developerRepository.findByEmail(email)
                    .filter(existing -> !existing.getId().equals(currentDeveloperId))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Email is already registered");
                    });
        }

        if (phoneNumber != null) {

            developerRepository.findByPhoneNumber(phoneNumber)
                    .filter(existing -> !existing.getId().equals(currentDeveloperId))
                    .ifPresent(existing -> {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Phone number is already registered");
                    });
        }
    }

    // Convert skill names into Skill database records
    private List<Skill> resolveSkills(List<String> skillNames) {

        List<Skill> resolvedSkills = new ArrayList<>();

        if (skillNames == null) {
            return resolvedSkills;
        }

        for (String skillName : skillNames) {

            if (skillName == null || skillName.isBlank()) {
                continue;
            }

            Skill skill = skillRepository
                    .findByNameIgnoreCase(skillName.trim())
                    .orElseGet(() -> skillRepository.save(
                            new Skill(skillName.trim())));

            if (!resolvedSkills.contains(skill)) {
                resolvedSkills.add(skill);
            }
        }

        return resolvedSkills;
    }

    // Convert Developer entity into DeveloperResponse DTO
    private DeveloperResponse convertToResponse(Developer developer) {

        DeveloperResponse response = new DeveloperResponse();

        response.setId(developer.getId());
        response.setName(developer.getName());
        response.setEmail(developer.getEmail());
        response.setPhoneNumber(developer.getPhoneNumber());
        response.setBio(developer.getBio());
        response.setCity(developer.getCity());
        response.setLinkedInURL(developer.getLinkedInURL());
        response.setGithubInURL(developer.getGithubInURL());
        response.setYearsOfExperience(
                developer.getYearsOfExperience());

        if (developer.getSkills() != null) {
            response.setSkills(
                    developer.getSkills()
                            .stream()
                            .map(Skill::getName)
                            .collect(Collectors.toList()));
        } else {
            response.setSkills(new ArrayList<>());
        }

        response.setCreatedAt(developer.getCreatedAt());

        response.setUpdatedAt(developer.getUpdatedAt());

        return response;
    }
}