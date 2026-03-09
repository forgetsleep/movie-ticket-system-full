package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.VipMember;
import org.apache.ibatis.annotations.Mapper;

/**
 * VIP Member Mapper
 */
@Mapper
public interface VipMemberMapper extends BaseMapper<VipMember> {
}
