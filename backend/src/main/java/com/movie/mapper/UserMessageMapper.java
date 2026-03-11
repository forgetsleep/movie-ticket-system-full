package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.UserMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * User Message Mapper
 */
@Mapper
public interface UserMessageMapper extends BaseMapper<UserMessage> {
    // MyBatis-Plus provides basic CRUD operations
}
