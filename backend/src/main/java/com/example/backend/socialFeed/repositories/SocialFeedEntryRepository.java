package com.example.backend.socialFeed.repositories;

import com.example.backend.socialFeed.entities.SocialFeedEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SocialFeedEntryRepository extends JpaRepository<SocialFeedEntry, Long> {
}
