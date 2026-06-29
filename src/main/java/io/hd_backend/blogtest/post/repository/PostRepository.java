package io.hd_backend.blogtest.post.repository;

import io.hd_backend.blogtest.common.constant.ErrorCode;
import io.hd_backend.blogtest.common.exception.BusinessException;
import io.hd_backend.blogtest.post.domain.Post;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long> {
    Slice<Post> findAllByDeletedAtIsNull(Pageable pageable);

    Optional<Post> findByIdAndDeletedAtIsNull(Long id);

    default Post findByIdOrThrow(Long id){
        return findByIdAndDeletedAtIsNull(id).orElseThrow(()-> new BusinessException(ErrorCode.POST_NOT_FOUND));
    }
}
