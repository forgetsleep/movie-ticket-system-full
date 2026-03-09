package com.movie.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Hall Entity
 */
@Data
@TableName("hall")
public class Hall implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long cinemaId;

    private String name;

    private String type;

    private Integer rows;

    private Integer cols;

    private Integer totalSeats;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
