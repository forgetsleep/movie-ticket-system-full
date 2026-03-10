package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.domain.entity.Cinema;
import com.movie.domain.vo.CinemaVO;
import com.movie.mapper.CinemaMapper;
import com.movie.service.CinemaService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Cinema Service Implementation
 */
@Service
@RequiredArgsConstructor
public class CinemaServiceImpl implements CinemaService {

    private final CinemaMapper cinemaMapper;

    @Override
    public List<CinemaVO> getAllCinemas() {
        return cinemaMapper.selectList(null).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public CinemaVO getCinemaById(Long cinemaId) {
        Cinema cinema = cinemaMapper.selectById(cinemaId);
        if (cinema == null) {
            throw new BusinessException(ResponseCode.CINEMA_NOT_FOUND);
        }
        return convertToVO(cinema);
    }

    @Override
    public List<CinemaVO> searchCinemas(String keyword) {
        LambdaQueryWrapper<Cinema> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Cinema::getName, keyword)
                    .or().like(Cinema::getAddress, keyword));
        }
        return cinemaMapper.selectList(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private CinemaVO convertToVO(Cinema cinema) {
        CinemaVO vo = new CinemaVO();
        BeanUtils.copyProperties(cinema, vo);
        return vo;
    }
}
