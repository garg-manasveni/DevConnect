
package com.devconnect.DevConnect.service;

import com.devconnect.DevConnect.dto.developer.CreateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.UpdateDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.PatchDeveloperRequest;
import com.devconnect.DevConnect.dto.developer.DeveloperResponse;

import java.util.List;

public interface DeveloperService {

    List<DeveloperResponse> getAllDevelopers();

    DeveloperResponse getDeveloperById(Long id);

    List<DeveloperResponse> getDeveloperBySkill(String skill);

    DeveloperResponse createDeveloper(CreateDeveloperRequest request);

    DeveloperResponse replaceDeveloper(
            Long id,
            UpdateDeveloperRequest request
    );

    DeveloperResponse updateDeveloper(
            Long id,
            PatchDeveloperRequest request
    );
}