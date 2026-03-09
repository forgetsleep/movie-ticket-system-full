package com.movie.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * User Behavior Entity
 */
@Data
@TableName("user_behavior")
public class UserBehavior implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long movieId;

    private Integer behaviorType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
