package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.MovieSchedule;
import org.apache.ibatis.annotations.Mapper;

/**
 * Movie Schedule Mapper
 */
@Mapper
public interface MovieScheduleMapper extends BaseMapper<MovieSchedule> {
}
