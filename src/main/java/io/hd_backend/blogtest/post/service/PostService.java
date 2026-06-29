package io.hd_backend.blogtest.post.service;

import io.hd_backend.blogtest.post.domain.Post;
import io.hd_backend.blogtest.post.dto.*;
import io.hd_backend.blogtest.post.repository.PostRepository;
import io.hd_backend.blogtest.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;

    @Transactional
    public PostResponse save(User user, PostCreateRequest request){

        Post post = Post.builder()
                .title(request.title())
                .content(request.content())
                .authorId(user.getId())
                .build();

        Post savedPost = postRepository.save(post);
        return PostResponse.from(savedPost);
    }

    @Transactional
    public void deletePost(Long postId) {
        Post post = postRepository.findByIdOrThrow(postId);

        post.softDelete();
    }

    @Transactional
    public Post updatePost(Long postId, PostUpdateRequest request){
        Post post = postRepository.findByIdOrThrow(postId);

        post.update(
                request.title(),
                request.content()
        );

        return post;
    }

    @Transactional(readOnly = true)
    public PostListResponse getPosts(Pageable pageable) {
        Slice<Post> posts = postRepository.findAllByDeletedAtIsNull(pageable);

        Slice<PostInfo> postInfos = posts.map(post -> {
            PostInfo info = PostInfo.from(post);
            return info;
        });

        return PostListResponse.from(postInfos);
    }

    @Transactional(readOnly = true)
    public PostResponse getPost(Long postId) {
        Post post = postRepository.findByIdOrThrow(postId);
        return PostResponse.from(post);
    }
}
