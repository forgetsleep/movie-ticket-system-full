package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.Movie;
import org.apache.ibatis.annotations.Mapper;

/**
 * Movie Mapper
 */
@Mapper
public interface MovieMapper extends BaseMapper<Movie> {
}
