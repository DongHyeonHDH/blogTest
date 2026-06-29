package io.hd_backend.blogtest.post.dto;

import io.hd_backend.blogtest.post.domain.Post;
import java.util.List;

public record PostResponse(
        Long id,
        String title,
        String content,
        Long authorId

) {
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthorId()
        );
    }

    public static PostResponse from(PostInfo post) {
        return new PostResponse(
                post.id(),
                post.title(),
                post.content(),
                post.authorId()
        );
    }
}
