package com.example.backend.socialFeed.repositories;

import com.example.backend.socialFeed.entities.Like;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    @Query("SELECT s " +
            "FROM SocialFeedEntry s " +
            "JOIN Activity a " +
            "JOIN RegularUser r " +
            "WHERE s.id = :socialFeedEntryId " +
            "AND r.id = :userId")
    Like findBySocialFeedEntryIdAndUserId(@Param("socialFeedEntryId") Long socialFeedEntryId,
                                          @Param("userId") Long userId);
}
