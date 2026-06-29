package io.hd_backend.blogtest.comment.dto;

import org.springframework.data.domain.Slice;

import java.util.List;

public record CommentListResponse(
        List<CommentResponse> comments,
        int page,
        int size,
        boolean hasNext,
        long totalCount
) {
    public static CommentListResponse from(Slice<CommentInfo> slice, long totalCount) {
        return new CommentListResponse(
                slice.getContent()
                        .stream()
                        .map(c -> CommentResponse.from(c))
                        .toList(),
                slice.getNumber(),
                slice.getSize(),
                slice.hasNext(),
                totalCount
        );
    }
}
