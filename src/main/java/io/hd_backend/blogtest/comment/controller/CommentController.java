package io.hd_backend.blogtest.comment.controller;

import io.hd_backend.blogtest.comment.dto.CommentCreateRequest;
import io.hd_backend.blogtest.comment.dto.CommentListResponse;
import io.hd_backend.blogtest.comment.dto.CommentResponse;
import io.hd_backend.blogtest.comment.service.CommentService;
import io.hd_backend.blogtest.common.constant.SuccessCode;
import io.hd_backend.blogtest.common.dto.ApiResponse;
import io.hd_backend.blogtest.user.domain.User;
import io.hd_backend.blogtest.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/posts/{postId}/comments")
public class CommentController {

    private final CommentService commentService;
    private final UserService userService;

    // 댓글 생성
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CommentResponse> saveComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentCreateRequest request,
            Principal principal
    ) {
        User user = userService.getUserByEmail(principal.getName());
        CommentResponse savedComment = commentService.save(user, postId, request);
        return ApiResponse.created(savedComment, SuccessCode.COMMENT_CREATED.getSuccessMessage());
    }

    // 댓글 삭제
    @DeleteMapping("/{commentId}")
    public ApiResponse<Void> deleteComment(
            @PathVariable Long commentId
    ) {
        commentService.deleteComment(commentId);
        return ApiResponse.ok(SuccessCode.COMMENT_DELETED.getSuccessMessage());
    }


    // 댓글 다건 조회
    @GetMapping
    public ApiResponse<CommentListResponse> getComments(
            @PathVariable Long postId,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        CommentListResponse comments = commentService.getComments(postId, pageable);
        return ApiResponse.ok(comments, SuccessCode.COMMENT_READ.getSuccessMessage());
    }
}
