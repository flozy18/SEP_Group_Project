package com.example.backend.socialFeed.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@Data
public class Comment {

    @Id
    private Long id;
    private Long userId;
    private String content;
    @ManyToOne(cascade = CascadeType.ALL)
    private SocialFeedEntry socialFeedEntry;
}
