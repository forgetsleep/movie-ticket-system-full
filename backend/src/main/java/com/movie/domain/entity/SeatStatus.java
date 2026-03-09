package com.movie.domain.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Seat Status Entity
 */
@Data
@TableName("seat_status")
public class SeatStatus implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long scheduleId;

    private Integer seatRow;

    private Integer seatCol;

    private String seatCode;

    private Integer status;

    private Long userId;

    private LocalDateTime lockExpireTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
