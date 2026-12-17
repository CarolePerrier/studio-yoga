package com.openclassrooms.starterjwt.repository;

import com.openclassrooms.starterjwt.models.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    @Modifying
    @Query(
            value = "DELETE FROM participate WHERE user_id = :userId",
            nativeQuery = true
    )
    void deleteParticipationsByUserId(@Param("userId") Long userId);
}
