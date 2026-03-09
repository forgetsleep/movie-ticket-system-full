package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.Cinema;
import org.apache.ibatis.annotations.Mapper;

/**
 * Cinema Mapper
 */
@Mapper
public interface CinemaMapper extends BaseMapper<Cinema> {
}
