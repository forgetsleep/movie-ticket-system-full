package com.movie.controller;

import com.movie.domain.vo.ScheduleVO;
import com.movie.domain.vo.SeatVO;
import com.movie.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Schedule Controller
 */
@Tag(name = "Schedule Management", description = "Movie schedule query APIs")
@RestController
@RequestMapping("/schedules")
@RequiredArgsConstructor
public class ScheduleController {

    private final ScheduleService scheduleService;

    /**
     * Get schedules by movie
     */
    @Operation(summary = "Get schedules by movie")
    @GetMapping("/movie/{movieId}")
    public List<ScheduleVO> getSchedulesByMovie(
            @Parameter(description = "Movie ID") @PathVariable("movieId") Long movieId,
            @Parameter(description = "Date (yyyy-MM-dd)") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        LocalDate queryDate = date != null ? date : LocalDate.now();
        return scheduleService.getSchedulesByMovie(movieId, queryDate);
    }

    /**
     * Get schedules by cinema
     */
    @Operation(summary = "Get schedules by cinema")
    @GetMapping("/cinema/{cinemaId}")
    public List<ScheduleVO> getSchedulesByCinema(
            @Parameter(description = "Cinema ID") @PathVariable("cinemaId") Long cinemaId,
            @Parameter(description = "Date (yyyy-MM-dd)") @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        LocalDate queryDate = date != null ? date : LocalDate.now();
        return scheduleService.getSchedulesByCinema(cinemaId, queryDate);
    }

    /**
     * Get schedule detail
     */
    @Operation(summary = "Get schedule detail")
    @GetMapping("/{id}")
    public ScheduleVO getScheduleDetail(
            @Parameter(description = "Schedule ID") @PathVariable("id") Long id
    ) {
        return scheduleService.getScheduleDetail(id);
    }

    /**
     * Get seat status for schedule
     */
    @Operation(summary = "Get seat status for schedule")
    @GetMapping("/{id}/seats")
    public List<SeatVO> getSeatStatus(
            @Parameter(description = "Schedule ID") @PathVariable("id") Long id
    ) {
        return scheduleService.getSeatStatus(id);
    }
}
