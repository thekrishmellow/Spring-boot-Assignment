package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwnerDeveloperId(Long developerId);

    boolean existsByOwnerDeveloperIdAndTitleIgnoreCase(Long ownerId, String title);

    boolean existsByOwnerDeveloperIdAndTitleIgnoreCaseAndProjectIdNot(Long ownerId, String title, Long projectId);

    @Query("SELECT DISTINCT p FROM Project p " +
            "JOIN FETCH p.owner " +
            "LEFT JOIN FETCH p.skills " +
            "ORDER BY p.projectId ASC")
    List<Project> findAllWithOwnerAndSkills();

    @Query("SELECT p FROM Project p " +
            "JOIN FETCH p.owner " +
            "LEFT JOIN FETCH p.skills " +
            "WHERE p.projectId = :id")
    Optional<Project> findByIdWithOwnerAndSkills(@Param("id") Long id);

    @Query("SELECT DISTINCT p FROM Project p " +
            "JOIN FETCH p.owner " +
            "LEFT JOIN FETCH p.skills " +
            "WHERE p.projectId IN (" +
            "  SELECT p2.projectId FROM Project p2 JOIN p2.skills s " +
            "  WHERE LOWER(s.name) = LOWER(:skillName)" +
            ") ORDER BY p.projectId ASC")
    List<Project> findProjectsBySkill(@Param("skillName") String skillName);

    @Query("SELECT DISTINCT p FROM Project p " +
            "JOIN FETCH p.owner " +
            "LEFT JOIN FETCH p.skills " +
            "WHERE p.owner.developerId = :developerId " +
            "OR p.projectId IN (" +
            "  SELECT pm.project.projectId FROM ProjectMember pm " +
            "  WHERE pm.developer.developerId = :developerId" +
            ") ORDER BY p.projectId ASC")
    List<Project> findProjectsByDeveloperId(@Param("developerId") Long developerId);
}
