package com.devconnect.DevConnect.repository;

import com.devconnect.DevConnect.model.Developer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DeveloperRepository extends JpaRepository<Developer, Long> {

    Optional<Developer> findByEmail(String email);

    List<Developer> findByEmailContaining(String domainName);

    Optional<Developer> findByPhoneNumber(String phoneNumber);

    Optional<Developer> findByEmailOrPhoneNumber(String email, String phoneNumber);

    boolean existsByEmailOrPhoneNumber(String email, String phoneNumber);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhoneNumber(String phoneNumber);

    boolean existsByLinkedInURL(String linkedInURL);

    boolean existsByGithubInURL(String githubInURL);

    boolean existsByEmailIgnoreCaseAndDeveloperIdNot(String email, Long developerId);

    boolean existsByPhoneNumberAndDeveloperIdNot(String phoneNumber, Long developerId);

    boolean existsByLinkedInURLAndDeveloperIdNot(String linkedInURL, Long developerId);

    boolean existsByGithubInURLAndDeveloperIdNot(String githubInURL, Long developerId);

    @Query("SELECT DISTINCT d FROM Developer d LEFT JOIN FETCH d.skills ORDER BY d.developerId ASC")
    List<Developer> findAllWithSkills();

    @Query("SELECT d FROM Developer d LEFT JOIN FETCH d.skills WHERE d.developerId = :id")
    Optional<Developer> findByIdWithSkills(@Param("id") Long id);

    @Query("SELECT DISTINCT d FROM Developer d LEFT JOIN FETCH d.skills " +
            "WHERE d.developerId IN (" +
            "  SELECT d2.developerId FROM Developer d2 JOIN d2.skills s " +
            "  WHERE LOWER(s.name) = LOWER(:skillName)" +
            ") ORDER BY d.developerId ASC")
    List<Developer> findDevelopersBySkill(@Param("skillName") String skillName);
}
