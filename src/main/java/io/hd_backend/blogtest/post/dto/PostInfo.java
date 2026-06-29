package io.hd_backend.blogtest.post.dto;

import io.hd_backend.blogtest.post.domain.Post;

import java.util.List;

public record PostInfo(
        Long id,
        String title,
        String content,
        Long authorId
){
    //썸네일 없는 경우 포스트
    public static PostInfo from(Post post) {

        return new PostInfo(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getAuthorId()
        );
    }


}
