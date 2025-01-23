package com.example.backend.socialFeed.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class SocialFeedEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    private Long activityId;
    @OneToMany(mappedBy = "socialFeedEntry", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Comment> comments;
    @OneToMany(mappedBy = "socialFeedEntry", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Like> likes;
}
