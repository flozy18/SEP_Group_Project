package com.example.backend.socialFeed.entities;

import com.example.backend.activity.entities.Activity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Data;

import java.util.List;

@Entity
@Data
public class SocialFeedEntry {

    @Id
    private Long id;
    @OneToOne
    private Activity activity;
    @OneToMany(cascade = CascadeType.ALL)
    private List<Comment> comments;
    @OneToMany(cascade = CascadeType.ALL)
    private List<Like> likes;
}
