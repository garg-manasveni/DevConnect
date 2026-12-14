
package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    // Search projects by required skills or tech stack
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.techStack ts " +
            "WHERE LOWER(ts.name) = LOWER(:skill) " +
            "OR EXISTS (" +
            "SELECT ps FROM Project p2 JOIN p2.skills ps " +
            "WHERE p2 = p AND LOWER(ps) = LOWER(:skill)" +
            ")")
    List<Project> findProjectsBySkill(@Param("skill") String skill);

    // Find projects owned by or joined by a developer
    @Query("SELECT DISTINCT p FROM Project p " +
            "LEFT JOIN p.members pm " +
            "WHERE p.projectOwner.id = :developerId " +
            "OR pm.developer.id = :developerId")
    List<Project> findProjectsByDeveloperId(
            @Param("developerId") Long developerId
    );
}