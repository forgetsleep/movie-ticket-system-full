package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.ReviewLike;
import org.apache.ibatis.annotations.Mapper;

/**
 * Review Like Mapper
 */
@Mapper
public interface ReviewLikeMapper extends BaseMapper<ReviewLike> {
}
