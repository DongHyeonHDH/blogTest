package io.hd_backend.blogtest.post.dto;

import org.springframework.data.domain.Slice;

import java.util.List;

public record PostListResponse(
        List<PostResponse> items,
        int page,
        int size,
        boolean hasNext
) {
    public static PostListResponse from(Slice<PostInfo> slice) {
        return new PostListResponse(
                slice.getContent()
                        .stream()
                        .map(p -> PostResponse.from(p))
                        .toList(),
                slice.getNumber(),
                slice.getSize(),
                slice.hasNext()
        );
    }
}
