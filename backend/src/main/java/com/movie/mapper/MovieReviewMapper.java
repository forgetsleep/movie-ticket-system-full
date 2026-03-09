package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.MovieReview;
import org.apache.ibatis.annotations.Mapper;

/**
 * Movie Review Mapper
 */
@Mapper
public interface MovieReviewMapper extends BaseMapper<MovieReview> {
}
