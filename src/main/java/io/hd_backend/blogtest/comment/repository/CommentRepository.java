package io.hd_backend.blogtest.comment.repository;

import io.hd_backend.blogtest.comment.domain.Comment;
import io.hd_backend.blogtest.common.constant.ErrorCode;
import io.hd_backend.blogtest.common.exception.BusinessException;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    Slice<Comment> findAllByPostIdAndDeletedAtIsNull(Long postId, Pageable pageable);

    long countByPostIdAndDeletedAtIsNull(Long postId);

    Optional<Comment> findByIdAndDeletedAtIsNull(Long id);
    default Comment findByIdOrThrow(Long id){
        return findByIdAndDeletedAtIsNull(id).orElseThrow(()-> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));
    }
}
