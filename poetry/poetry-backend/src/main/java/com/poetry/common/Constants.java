package com.poetry.common;

public class Constants {
    // 用户状态
    public static final int USER_STATUS_DISABLED = 0;
    public static final int USER_STATUS_NORMAL = 1;
    
    // 用户角色
    public static final int ROLE_USER = 0;
    public static final int ROLE_ADMIN = 1;
    
    // 性别
    public static final int GENDER_UNKNOWN = 0;
    public static final int GENDER_MALE = 1;
    public static final int GENDER_FEMALE = 2;
    
    // 诗词状态
    public static final int POETRY_STATUS_OFF = 0;
    public static final int POETRY_STATUS_ON = 1;
    
    // 学习状态
    public static final int STUDY_STATUS_NOT_STARTED = 0;
    public static final int STUDY_STATUS_LEARNING = 1;
    public static final int STUDY_STATUS_MASTERED = 2;
    
    // 点赞目标类型
    public static final int LIKE_TARGET_POETRY = 1;
    public static final int LIKE_TARGET_COMMENT = 2;
    
    // 评论状态
    public static final int COMMENT_STATUS_DELETED = 0;
    public static final int COMMENT_STATUS_NORMAL = 1;
    
    // 收藏夹公开状态
    public static final int FOLDER_PRIVATE = 0;
    public static final int FOLDER_PUBLIC = 1;
}
