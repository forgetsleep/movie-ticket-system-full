package com.movie.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.movie.common.exception.BusinessException;
import com.movie.common.result.ResponseCode;
import com.movie.domain.entity.*;
import com.movie.domain.vo.ScheduleVO;
import com.movie.domain.vo.SeatVO;
import com.movie.mapper.*;
import com.movie.service.ScheduleService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Schedule Service Implementation
 */
@Service
@RequiredArgsConstructor
public class ScheduleServiceImpl implements ScheduleService {

    private final MovieScheduleMapper scheduleMapper;
    private final HallMapper hallMapper;
    private final CinemaMapper cinemaMapper;
    private final MovieMapper movieMapper;
    private final SeatStatusMapper seatStatusMapper;

    @Override
    public List<ScheduleVO> getSchedulesByMovie(Long movieId, LocalDate date) {
        // Build date range for the query date
        LocalDateTime startOfDay = LocalDateTime.of(date, LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(date, LocalTime.MAX);

        LambdaQueryWrapper<MovieSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MovieSchedule::getMovieId, movieId)
                .between(MovieSchedule::getStartTime, startOfDay, endOfDay)
                .eq(MovieSchedule::getStatus, 1)
                .orderByAsc(MovieSchedule::getStartTime);

        return convertToVOList(scheduleMapper.selectList(wrapper));
    }

    @Override
    public List<ScheduleVO> getSchedulesByCinema(Long cinemaId, LocalDate date) {
        // Build date range for the query date
        LocalDateTime startOfDay = LocalDateTime.of(date, LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(date, LocalTime.MAX);

        // Get all halls for this cinema
        List<Hall> halls = hallMapper.selectList(
                new LambdaQueryWrapper<Hall>().eq(Hall::getCinemaId, cinemaId)
        );

        if (halls.isEmpty()) {
            return List.of();
        }

        List<Long> hallIds = halls.stream().map(Hall::getId).collect(Collectors.toList());

        LambdaQueryWrapper<MovieSchedule> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(MovieSchedule::getHallId, hallIds)
                .between(MovieSchedule::getStartTime, startOfDay, endOfDay)
                .eq(MovieSchedule::getStatus, 1)
                .orderByAsc(MovieSchedule::getStartTime);

        return convertToVOList(scheduleMapper.selectList(wrapper));
    }

    @Override
    public ScheduleVO getScheduleDetail(Long scheduleId) {
        MovieSchedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new BusinessException(ResponseCode.SCHEDULE_NOT_FOUND);
        }

        List<ScheduleVO> result = convertToVOList(List.of(schedule));
        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<SeatVO> getSeatStatus(Long scheduleId) {
        // Get schedule info
        MovieSchedule schedule = scheduleMapper.selectById(scheduleId);
        if (schedule == null) {
            throw new BusinessException(ResponseCode.SCHEDULE_NOT_FOUND);
        }

        // Get hall info
        Hall hall = hallMapper.selectById(schedule.getHallId());
        if (hall == null) {
            throw new BusinessException(ResponseCode.CINEMA_NOT_FOUND);
        }

        // Get all seat statuses for this schedule
        List<SeatStatus> seatStatuses = seatStatusMapper.selectList(
                new LambdaQueryWrapper<SeatStatus>().eq(SeatStatus::getScheduleId, scheduleId)
        );

        // Create seat map
        Map<String, SeatStatus> seatMap = seatStatuses.stream()
                .collect(Collectors.toMap(SeatStatus::getSeatCode, s -> s));

        // Generate all seats for the hall
        List<SeatVO> seats = new java.util.ArrayList<>();
        for (int row = 1; row <= hall.getRowCount(); row++) {
            for (int col = 1; col <= hall.getColCount(); col++) {
                String seatCode = row + "-" + col;
                SeatVO seat = new SeatVO();
                seat.setSeatRow(row);
                seat.setSeatCol(col);
                seat.setSeatCode(seatCode);

                SeatStatus status = seatMap.get(seatCode);
                if (status != null) {
                    seat.setId(status.getId());
                    seat.setStatus(status.getStatus());
                } else {
                    seat.setStatus(1); // Available by default
                }
                seats.add(seat);
            }
        }

        return seats;
    }

    /**
     * Convert schedule entities to VO list
     */
    private List<ScheduleVO> convertToVOList(List<MovieSchedule> schedules) {
        // Collect all related IDs
        List<Long> movieIds = schedules.stream().map(MovieSchedule::getMovieId).distinct().collect(Collectors.toList());
        List<Long> hallIds = schedules.stream().map(MovieSchedule::getHallId).distinct().collect(Collectors.toList());

        // Fetch related entities
        final Map<Long, Movie> movieMap;
        if (!movieIds.isEmpty()) {
            movieMap = movieMapper.selectBatchIds(movieIds).stream()
                    .collect(Collectors.toMap(Movie::getId, m -> m));
        } else {
            movieMap = new HashMap<>();
        }

        final Map<Long, Hall> hallMap;
        if (!hallIds.isEmpty()) {
            hallMap = hallMapper.selectBatchIds(hallIds).stream()
                    .collect(Collectors.toMap(Hall::getId, h -> h));
        } else {
            hallMap = new HashMap<>();
        }

        List<Long> cinemaIds = hallMap.values().stream().map(Hall::getCinemaId).distinct().collect(Collectors.toList());
        final Map<Long, Cinema> cinemaMap;
        if (!cinemaIds.isEmpty()) {
            cinemaMap = cinemaMapper.selectBatchIds(cinemaIds).stream()
                    .collect(Collectors.toMap(Cinema::getId, c -> c));
        } else {
            cinemaMap = new HashMap<>();
        }

        // Convert to VO
        return schedules.stream().map(schedule -> {
            ScheduleVO vo = new ScheduleVO();
            BeanUtils.copyProperties(schedule, vo);

            Movie movie = movieMap.get(schedule.getMovieId());
            Hall hall = hallMap.get(schedule.getHallId());
            Cinema cinema = cinemaMap.get(hall.getCinemaId());

            vo.setMovieTitle(movie != null ? movie.getTitle() : null);
            vo.setMoviePoster(movie != null ? movie.getPoster() : null);
            vo.setHallName(hall != null ? hall.getName() : null);
            vo.setHallType(hall != null ? hall.getType() : null);
            vo.setCinemaId(cinema != null ? cinema.getId() : null);
            vo.setCinemaName(cinema != null ? cinema.getName() : null);
            vo.setCinemaAddress(cinema != null ? cinema.getAddress() : null);
            vo.setRowCount(hall != null ? hall.getRowCount() : null);
            vo.setColCount(hall != null ? hall.getColCount() : null);

            return vo;
        }).collect(Collectors.toList());
    }
}
