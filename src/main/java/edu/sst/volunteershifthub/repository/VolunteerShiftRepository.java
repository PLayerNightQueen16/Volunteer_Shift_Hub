package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.VolunteerShift;

import org.springframework.data.domain.Page; //Represents paginated results
import org.springframework.data.domain.Pageable; //Contains pagination and sorting information
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {

    //Returns a Page instead of a List and accepts Pageable
    @Query("SELECT DISTINCT v FROM VolunteerShift v JOIN v.tags t WHERE LOWER(t) = LOWER(:tag)")
    Page<VolunteerShift> findDistinctByTag(
            @Param("tag") String tag,
            Pageable pageable);

    //Add Pageable for paginated owner-based results
    Page<VolunteerShift> findByOwner_Id(Long ownerId, Pageable pageable);
}