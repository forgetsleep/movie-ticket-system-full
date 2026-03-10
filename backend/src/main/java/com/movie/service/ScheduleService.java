package com.movie.service;

import com.movie.domain.vo.ScheduleVO;
import com.movie.domain.vo.SeatVO;

import java.time.LocalDate;
import java.util.List;

/**
 * Schedule Service Interface
 */
public interface ScheduleService {

    /**
     * Get schedules by movie ID
     */
    List<ScheduleVO> getSchedulesByMovie(Long movieId, LocalDate date);

    /**
     * Get schedules by cinema ID
     */
    List<ScheduleVO> getSchedulesByCinema(Long cinemaId, LocalDate date);

    /**
     * Get schedule detail by ID
     */
    ScheduleVO getScheduleDetail(Long scheduleId);

    /**
     * Get seat status for schedule
     */
    List<SeatVO> getSeatStatus(Long scheduleId);
}
