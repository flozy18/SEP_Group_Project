package com.example.backend.socialFeed.services;

import com.example.backend.socialFeed.dtos.CommentResponse;
import com.example.backend.socialFeed.entities.Comment;
import com.example.backend.socialFeed.entities.SocialFeedEntry;
import com.example.backend.socialFeed.repositories.CommentRepository;
import com.example.backend.socialFeed.repositories.SocialFeedEntryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CommentService {

    private final SocialFeedEntryRepository socialFeedEntryRepository;
    private final CommentRepository commentRepository;

    @Autowired
    public CommentService(SocialFeedEntryRepository socialFeedEntryRepository, CommentRepository commentRepository) {
        this.socialFeedEntryRepository = socialFeedEntryRepository;
        this.commentRepository = commentRepository;
    }

    public List<CommentResponse> getComments(Long socialFeedEntryId) {
        SocialFeedEntry socialFeedEntry = socialFeedEntryRepository.findById(socialFeedEntryId)
                .orElseThrow(() ->
                        new RuntimeException("Ein SocialFeed mit der id:" + socialFeedEntryId + " konnte nicht gefunden werden.")
                );


        List<CommentResponse> commentResponses = new ArrayList<>();

        for(Comment comment: socialFeedEntry.getComments()) {
            CommentResponse c = new CommentResponse();

            c.setCommentId(comment.getId());
            c.setContent(comment.getContent());
            c.setUserId(comment.getUserId());

            commentResponses.add(c);
        }

        return commentResponses;
    }

    public List<CommentResponse> deleteAComment(Long socialFeedEntryId, Long commentId) {
        return null;
    }

    public List<CommentResponse> editAComment(Long socialFeedEntryId, Long commentId) {
        return null;
    }

    public List<CommentResponse> addAComment(Long socialFeedEntryId, Long userId, String content) {
        return null;
    }
}
