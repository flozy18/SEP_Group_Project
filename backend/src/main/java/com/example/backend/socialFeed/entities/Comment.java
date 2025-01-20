package com.example.backend.socialFeed.entities;

import com.example.backend.socialFeed.entities.enums.CommentStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Data
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private Long authorId;
    private String content;
    @Enumerated
    private CommentStatus commentStatus;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "social_feed_entry_id")
    private SocialFeedEntry socialFeedEntry;
}
