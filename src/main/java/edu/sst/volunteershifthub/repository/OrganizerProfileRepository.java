package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;

import java.util.Optional;

import org.springframework.data.domain.Page; //Represents a paginated result
import org.springframework.data.domain.Pageable; //Contains page number, size, and sorting information
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {

    @Query("SELECT o FROM OrganizerProfile o WHERE LOWER(o.contactEmail) = LOWER(:email)")
    Optional<OrganizerProfile> findByEmailIgnoreCase(@Param("email") String email);

    // CHANGED: Returns a Page instead of a List and accepts Pageable.
    @Query("SELECT DISTINCT o FROM OrganizerProfile o JOIN o.tags t WHERE LOWER(t) = LOWER(:tag)")
    Page<OrganizerProfile> findDistinctByTag(
            @Param("tag") String tag,
            Pageable pageable);
}
