package com.example.backend.socialFeed.repositories;

import com.example.backend.socialFeed.entities.SocialFeedEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SocialFeedEntryRepository extends JpaRepository<SocialFeedEntry, Long> {

    @Query("SELECT s " +
            "FROM SocialFeedEntry s " +
            "JOIN Activity a " +
            "WHERE a.id = :activityId")
    SocialFeedEntry findByActivityId(@Param("activityId") Long activityId);

    @Query("SELECT s " +
            "FROM SocialFeedEntry s " +
            "JOIN FETCH Like l " +
            "JOIN FETCH Activity a " +
            "JOIN FETCH UserProfile u " +
            "ON l.socialFeedEntry = s " +
            "WHERE s.id = :socialFeedEntryId")
    SocialFeedEntry findByIdWithLikes(@Param("socialFeedEntryId") Long socialFeedEntryId);
}
