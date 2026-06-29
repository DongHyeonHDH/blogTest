package io.hd_backend.blogtest.post.domain;

import io.hd_backend.blogtest.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Entity
@Table(name = "posts")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private Long authorId;

    @Builder
    public Post(
            String title,
            String content,
            Long authorId
    ) {
        this.title = title;
        this.content = content;
        this.authorId = authorId;
    }

    public void softDelete() {
        setDeletedAt();
    }

    public void update(
            String title,
            String content
    ) {
        this.title = title;
        this.content = content;

    }

}