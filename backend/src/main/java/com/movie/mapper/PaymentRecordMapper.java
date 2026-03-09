package com.movie.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.movie.domain.entity.PaymentRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * Payment Record Mapper
 */
@Mapper
public interface PaymentRecordMapper extends BaseMapper<PaymentRecord> {
}
