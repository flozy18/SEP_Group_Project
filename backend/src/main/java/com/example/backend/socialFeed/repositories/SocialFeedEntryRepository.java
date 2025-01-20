package com.example.backend.socialFeed.repositories;

import com.example.backend.socialFeed.entities.SocialFeedEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SocialFeedEntryRepository extends JpaRepository<SocialFeedEntry, Long> {

    SocialFeedEntry findByActivityId(@Param("activityId") Long activityId);
}
