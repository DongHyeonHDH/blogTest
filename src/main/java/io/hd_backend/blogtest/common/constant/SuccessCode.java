package io.hd_backend.blogtest.common.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SuccessCode {

    //USER
    USER_CREATED("가입되었습니다."),
    USER_LOGIN("로그인되었습니다."),
    USER_LOGOUT("로그아웃되었습니다."),

    //Comment
    COMMENT_DELETED("댓글이 정상적으로 삭제되었습니다."),
    COMMENT_CREATED("댓글이 정상적으로 생성되었습니다."),
    COMMENT_READ("댓글들이 정상적으로 조회되었습니다."),

    //Post
    POST_CREATED("게시물이 정상적으로 생성되었습니다."),
    POST_UPDATED("게시물이 정상적으로 수정되었습니다."),
    POST_READ("게시물들이 정상적으로 조회되었습니다."),
    POST_READ_SINGLE("게시물이 정상적으로 조회되었습니다."),
    POST_DELETED("게시물이 정상적으로 삭제되었습니다."),

    ;



    private final String successMessage;

}
