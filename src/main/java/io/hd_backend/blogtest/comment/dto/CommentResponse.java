package io.hd_backend.blogtest.comment.dto;

import io.hd_backend.blogtest.comment.domain.Comment;
import io.hd_backend.blogtest.user.domain.User;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        Long postId,
        Long authorId,
        String authorNickname,
        String content,
        LocalDateTime deletedAt,
        Long parentId,
        LocalDateTime createdAt
) {
    public static CommentResponse from(Comment comment, User user) {
        return new CommentResponse(
                comment.getId(),
                comment.getPostId(),
                user.getId(),
                user.getNickname(),
                comment.getContent(),
                comment.getDeletedAt(),
                comment.getParentId(),
                comment.getCreatedAt()
        );
    }

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getPostId(),
                comment.getAuthorId(),
                comment.getAuthorNickname(),
                comment.getContent(),
                comment.getDeletedAt(),
                comment.getParentId(),
                comment.getCreatedAt()
        );
    }

    public static CommentResponse from(CommentInfo comment) {
        return new CommentResponse(
                comment.id(),
                comment.postId(),
                comment.authorId(),
                comment.authorNickname(),
                comment.content(),
                comment.deletedAt(),
                comment.parentId(),
                comment.createdAt()
        );
    }
}