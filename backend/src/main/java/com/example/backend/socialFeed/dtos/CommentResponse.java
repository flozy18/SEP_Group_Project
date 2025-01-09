package com.example.backend.socialFeed.dtos;

import lombok.Data;

@Data
public class CommentResponse {
    private Long commentId;
    private Long userId;
    private String content;
}
