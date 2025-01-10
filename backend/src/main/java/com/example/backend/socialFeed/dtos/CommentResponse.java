package com.example.backend.socialFeed.dtos;

import com.example.backend.socialFeed.entities.enums.CommentStatus;
import lombok.Data;

@Data
public class CommentResponse {
    private Long commentId;
    private Long authorId;
    private String content;
    private CommentStatus commentStatus;
}
