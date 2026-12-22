package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {

    @Query("SELECT o FROM OrganizerProfile o WHERE LOWER(o.contactEmail) = LOWER(:email)")
    Optional<OrganizerProfile> findByEmailIgnoreCase(@Param("email") String email);

    @Query("SELECT DISTINCT o FROM OrganizerProfile o JOIN o.tags t WHERE LOWER(t) = LOWER(:tag)")
    List<OrganizerProfile> findDistinctByTag(@Param("tag") String tag);
}
