package com.example.backend.socialFeed.repositories;

import com.example.backend.socialFeed.entities.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    @Query("SELECT l " +
            "FROM Like l " +
            "JOIN FETCH l.socialFeedEntry s " +
            "WHERE s.activityId = :activityId")
    List<Like> findByActivityId(@Param("activityId") Long activityId);

    @Query("SELECT l " +
            "FROM Like l " +
            "WHERE l.userId = :userId")
    List<Like> findByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("DELETE FROM Like l " +
            "WHERE l.socialFeedEntry.id = :socialFeedEntryId " +
            "AND l.userId = :userId")
    void deleteBySocialFeedEntryIdAndUserId(@Param("socialFeedEntryId") Long socialFeedEntryId,
                                            @Param("userId") Long userId);

}
