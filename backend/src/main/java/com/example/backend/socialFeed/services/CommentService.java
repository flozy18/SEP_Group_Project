package com.example.backend.socialFeed.services;

import com.example.backend.socialFeed.dtos.CommentResponse;
import com.example.backend.socialFeed.entities.Comment;
import com.example.backend.socialFeed.entities.SocialFeedEntry;
import com.example.backend.socialFeed.entities.enums.CommentStatus;
import com.example.backend.socialFeed.repositories.CommentRepository;
import com.example.backend.socialFeed.repositories.SocialFeedEntryRepository;
import com.example.backend.user.entities.UserAccount;
import com.example.backend.user.entities.enums.Role;
import com.example.backend.user.repositories.UserAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CommentService {

    private final SocialFeedEntryRepository socialFeedEntryRepository;
    private final CommentRepository commentRepository;
    private final UserAccountRepository userAccountRepository;

    @Autowired
    public CommentService(SocialFeedEntryRepository socialFeedEntryRepository, CommentRepository commentRepository, UserAccountRepository userAccountRepository) {
        this.socialFeedEntryRepository = socialFeedEntryRepository;
        this.commentRepository = commentRepository;
        this.userAccountRepository = userAccountRepository;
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
            c.setAuthorId(comment.getAuthorId());
            c.setCommentStatus(comment.getCommentStatus());

            commentResponses.add(c);
        }

        return commentResponses;
    }

    //Lydie: hab bisschen angepasst damit es mit Frontend passt

    public List<CommentResponse> getCommentsByActivityId(Long activityId) {
        SocialFeedEntry socialFeedEntry = socialFeedEntryRepository.findByActivityId(activityId);

        List<CommentResponse> commentResponses = new ArrayList<>();

        for(Comment comment: socialFeedEntry.getComments()) {
            CommentResponse c = new CommentResponse();

            c.setCommentId(comment.getId());
            c.setContent(comment.getContent());
            c.setAuthorId(comment.getAuthorId());
            c.setCommentStatus(comment.getCommentStatus());
           // c.setAuthorName(comment.getAuthorName());


            // authorName korrekt setzen
            UserAccount userAccount = userAccountRepository.findById(comment.getAuthorId())
                    .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));
            c.setAuthorName(userAccount.getUsername());

            commentResponses.add(c);
        }

        return commentResponses;
    }

    public void addAComment(Long socialFeedEntryId, Long authorId, String content) {
        SocialFeedEntry socialFeedEntry = socialFeedEntryRepository.findById(socialFeedEntryId)
                .orElseThrow(() ->
                        new RuntimeException("Ein SocialFeed mit der id:" + socialFeedEntryId + " konnte nicht gefunden werden.")
                );

        Comment comment = new Comment();
        comment.setCommentStatus(CommentStatus.ACTIVE);
        comment.setContent(content);
        comment.setAuthorId(authorId);
        comment.setSocialFeedEntry(socialFeedEntry);

        socialFeedEntry.getComments().add(comment);

        socialFeedEntryRepository.save(socialFeedEntry);
    }

    public void removeAComment(Long commentId, Long removerId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() ->
                        new RuntimeException("Ein Kommentar mit der id:" + commentId + " konnte nicht gefunden werden.")
                );

        if(comment.getAuthorId().equals(removerId)) {
            comment.setCommentStatus(CommentStatus.REMOVED_BY_AUTHOR);
            commentRepository.save(comment);
        }
        else {
            UserAccount userAccount = userAccountRepository.findUserAccountById(removerId);
            if(userAccount.getRole().equals(Role.ADMIN)) {
                comment.setCommentStatus(CommentStatus.REMOVED_BY_ADMIN);
                commentRepository.save(comment);
            }
        }
    }
}
