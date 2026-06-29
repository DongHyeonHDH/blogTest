package io.hd_backend.blogtest.comment.dto;

public record CommentCreateRequest(
        String content,
        Long parentId
) {
}

