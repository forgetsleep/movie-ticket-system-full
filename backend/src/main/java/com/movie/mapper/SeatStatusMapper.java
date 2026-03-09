package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.SeatStatus;
import org.apache.ibatis.annotations.Mapper;

/**
 * Seat Status Mapper
 */
@Mapper
public interface SeatStatusMapper extends BaseMapper<SeatStatus> {
}
