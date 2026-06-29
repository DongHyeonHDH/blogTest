package io.hd_backend.blogtest.comment.service;

import io.hd_backend.blogtest.comment.domain.Comment;
import io.hd_backend.blogtest.comment.dto.CommentCreateRequest;
import io.hd_backend.blogtest.comment.dto.CommentInfo;
import io.hd_backend.blogtest.comment.dto.CommentListResponse;
import io.hd_backend.blogtest.comment.dto.CommentResponse;
import io.hd_backend.blogtest.comment.repository.CommentRepository;
import io.hd_backend.blogtest.user.domain.User;
import io.hd_backend.blogtest.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;
    private final UserService userService;

    @Transactional
    public CommentResponse save(User user, Long postId, CommentCreateRequest request){

        Comment comment = Comment.builder()
                .postId(postId)
                .content(request.content())
                .authorId(user.getId())
                .authorNickname(user.getNickname())
                .parentId(request.parentId())
                .build();

        commentRepository.save(comment);

        return CommentResponse.from(comment, user);
    }

    @Transactional
    public void deleteComment(Long postId) {
        Comment comment = commentRepository.findByIdOrThrow(postId);

        comment.softDelete();
    }

    @Transactional(readOnly = true)
    public CommentListResponse getComments(Long postId, Pageable pageable) {
        Slice<CommentInfo> commentInfos =
                commentRepository.findAllByPostIdAndDeletedAtIsNull(postId, pageable)
                        .map(CommentInfo::from);
        long totalCount = commentRepository.countByPostIdAndDeletedAtIsNull(postId);

        return CommentListResponse.from(commentInfos, totalCount);
    }
}
