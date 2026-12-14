
package com.devconnect.DevConnect.controller;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;

import com.devconnect.DevConnect.service.DeveloperService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/developers")
public class DeveloperController {

    private final DeveloperService developerService;

    public DeveloperController(DeveloperService developerService) {
        this.developerService = developerService;
    }

    // 1. Get all developers
    @GetMapping
    public ResponseEntity<List<DeveloperResponse>> getAllDevelopers() {

        List<DeveloperResponse> developers =
                developerService.getAllDevelopers();

        return ResponseEntity.ok(developers);
    }

    // 2. Get developer by ID
    @GetMapping("/{id}")
    public ResponseEntity<DeveloperResponse> getDeveloperById(
            @PathVariable Long id
    ) {

        DeveloperResponse developer =
                developerService.getDeveloperById(id);

        return ResponseEntity.ok(developer);
    }

    // 3. Search developers by skill
    @GetMapping("/search")
    public ResponseEntity<List<DeveloperResponse>> searchDevelopersBySkill(
            @RequestParam String skill
    ) {

        List<DeveloperResponse> developers =
                developerService.getDeveloperBySkill(skill);

        return ResponseEntity.ok(developers);
    }

    // 4. Create a new developer
    @PostMapping
    public ResponseEntity<DeveloperResponse> createDeveloper(
            @RequestBody CreateDeveloperRequest request
    ) {

        DeveloperResponse createdDeveloper =
                developerService.createDeveloper(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdDeveloper);
    }

    // 5. Replace developer details (PUT)
    @PutMapping("/{id}")
    public ResponseEntity<DeveloperResponse> replaceDeveloper(
            @PathVariable Long id,
            @RequestBody UpdateDeveloperRequest request
    ) {

        DeveloperResponse updatedDeveloper =
                developerService.replaceDeveloper(id, request);

        return ResponseEntity.ok(updatedDeveloper);
    }

    // 6. Partially update developer details (PATCH)
    @PatchMapping("/{id}")
    public ResponseEntity<DeveloperResponse> updateDeveloper(
            @PathVariable Long id,
            @RequestBody PatchDeveloperRequest request
    ) {

        DeveloperResponse updatedDeveloper =
                developerService.updateDeveloper(id, request);

        return ResponseEntity.ok(updatedDeveloper);
    }
}