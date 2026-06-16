package com.poetry.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long poetryId;
    private String poetryTitle;
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Long parentId;
    private Long replyUserId;
    private String replyUsername;
    private String replyNickname;
    private String content;
    private Integer likeCount;
    private Integer status;
    private LocalDateTime createTime;
    private Boolean isLiked;
    private List<CommentVO> replies;
}
