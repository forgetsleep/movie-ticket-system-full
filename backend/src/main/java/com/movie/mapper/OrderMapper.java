package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * Order Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
