package com.example.backend.socialFeed.dtos;

import com.example.backend.socialFeed.entities.enums.CommentStatus;
import lombok.Data;

//Lydie: hab bisschen angepasst damit es mit Frontend passt
@Data
public class CommentResponse {
    private Long commentId;
    private Long authorId;
    private String content;
    private String authorName;
    private CommentStatus commentStatus;
}
