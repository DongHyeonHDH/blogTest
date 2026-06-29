package io.hd_backend.blogtest.post.controller;

import io.hd_backend.blogtest.common.constant.SuccessCode;
import io.hd_backend.blogtest.common.dto.ApiResponse;
import io.hd_backend.blogtest.post.domain.Post;
import io.hd_backend.blogtest.post.dto.PostCreateRequest;
import io.hd_backend.blogtest.post.dto.PostListResponse;
import io.hd_backend.blogtest.post.dto.PostResponse;
import io.hd_backend.blogtest.post.dto.PostUpdateRequest;
import io.hd_backend.blogtest.post.service.PostService;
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
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final UserService userService;

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<PostResponse> savePost(
            @Valid @RequestBody PostCreateRequest request,
            Principal principal
    ) {
        User user = userService.getUserByEmail(principal.getName());
        PostResponse savedPost = postService.save(user,request);
        return ApiResponse.created(savedPost, SuccessCode.POST_CREATED.getSuccessMessage());
    }

    // 게시물 삭제
    @DeleteMapping("/{postId}")
    public ApiResponse<Void> deletePost(
            @PathVariable Long postId
    ) {
        postService.deletePost(postId);

        return ApiResponse.ok(SuccessCode.POST_DELETED.getSuccessMessage());
    }

    //게시물 수정
    @PutMapping("/{postId}")
    public ApiResponse<Post> updatePost(
            @PathVariable Long postId,
            @Valid @RequestBody PostUpdateRequest request
    ) {
        Post updatedPost = postService.updatePost(postId, request);

        return ApiResponse.ok(updatedPost, SuccessCode.POST_UPDATED.getSuccessMessage());
    }

    // 게시물 다건 조회
    @GetMapping
    public ApiResponse<PostListResponse> getPosts(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable
    ) {
        PostListResponse posts = postService.getPosts(pageable);
        return ApiResponse.ok(posts,SuccessCode.POST_READ.getSuccessMessage());
    }

    // 게시글 단건 조회
    @GetMapping("/{postId}")
    public ApiResponse<PostResponse> getPost(
            @PathVariable Long postId
    ) {
        return ApiResponse.ok(postService.getPost(postId),SuccessCode.POST_READ_SINGLE.getSuccessMessage());
    }
}
