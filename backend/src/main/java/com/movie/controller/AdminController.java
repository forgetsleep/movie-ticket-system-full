package com.movie.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.result.Result;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.dto.CreateMovieDTO;
import com.movie.domain.dto.CreateScheduleDTO;
import com.movie.domain.entity.Movie;
import com.movie.domain.entity.Order;
import com.movie.domain.entity.User;
import com.movie.domain.vo.MovieVO;
import com.movie.mapper.OrderMapper;
import com.movie.mapper.UserMapper;
import com.movie.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Admin Controller - Management APIs
 */
@Tag(name = "Admin Management", description = "Administrator APIs for system management")
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserMapper userMapper;
    private final OrderMapper orderMapper;
    private final AdminService adminService;

    private void checkAdmin() {
        if (!SecurityUtils.isAdmin()) {
            throw new RuntimeException("Admin access required");
        }
    }

    // ==================== Statistics ====================

    @Operation(summary = "Get dashboard statistics")
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        checkAdmin();

        Map<String, Object> stats = new HashMap<>();

        // User statistics
        Long totalUsers = userMapper.selectCount(null);
        Long activeUsers = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getStatus, 1)
        );

        // Movie statistics
        Long totalMovies = adminService.getAllMovies(1, 1).getTotal();
        Long showingMovies = userMapper.selectCount(null); // Simplified

        // Order statistics
        Long totalOrders = orderMapper.selectCount(null);
        Long todayOrders = orderMapper.selectCount(
                new LambdaQueryWrapper<Order>()
                        .ge(Order::getCreateTime, LocalDateTime.now().toLocalDate().atStartOfDay())
        );

        stats.put("totalUsers", totalUsers);
        stats.put("activeUsers", activeUsers);
        stats.put("totalMovies", totalMovies);
        stats.put("showingMovies", showingMovies);
        stats.put("totalOrders", totalOrders);
        stats.put("todayOrders", todayOrders);

        return Result.success(stats);
    }

    // ==================== User Management ====================

    @Operation(summary = "Get all users")
    @GetMapping("/users")
    public Page<User> getUsers(
            @Parameter(description = "Page number") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size
    ) {
        checkAdmin();
        return userMapper.selectPage(new Page<>(page, size), null);
    }

    @Operation(summary = "Toggle user status")
    @PutMapping("/users/{userId}/status")
    public Result<Void> toggleUserStatus(@PathVariable Long userId) {
        checkAdmin();

        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error(404, "User not found");
        }

        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        userMapper.updateById(user);

        return Result.success(
                user.getStatus() == 1 ? "User enabled" : "User disabled",
                null
        );
    }

    // ==================== Movie Management ====================

    @Operation(summary = "Get all movies")
    @GetMapping("/movies")
    public Page<MovieVO> getAllMovies(
            @Parameter(description = "Page number") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size
    ) {
        checkAdmin();
        return adminService.getAllMovies(page, size);
    }

    @Operation(summary = "Create new movie")
    @PostMapping("/movies")
    public Result<Movie> createMovie(@Valid @RequestBody CreateMovieDTO movieDTO) {
        checkAdmin();
        Movie movie = adminService.createMovie(movieDTO);
        return Result.success("Movie created successfully", movie);
    }

    @Operation(summary = "Update movie")
    @PutMapping("/movies/{movieId}")
    public Result<Movie> updateMovie(
            @PathVariable Long movieId,
            @Valid @RequestBody CreateMovieDTO movieDTO
    ) {
        checkAdmin();
        Movie movie = adminService.updateMovie(movieId, movieDTO);
        return Result.success("Movie updated successfully", movie);
    }

    @Operation(summary = "Delete movie")
    @DeleteMapping("/movies/{movieId}")
    public Result<Void> deleteMovie(@PathVariable Long movieId) {
        checkAdmin();
        adminService.deleteMovie(movieId);
        return Result.success("Movie deleted successfully", null);
    }

    @Operation(summary = "Update movie status")
    @PutMapping("/movies/{movieId}/status")
    public Result<Void> updateMovieStatus(
            @PathVariable Long movieId,
            @RequestParam Integer status
    ) {
        checkAdmin();
        adminService.updateMovieStatus(movieId, status);
        return Result.success("Movie status updated", null);
    }

    // ==================== Schedule Management ====================

    @Operation(summary = "Get all schedules")
    @GetMapping("/schedules")
    public Page<?> getAllSchedules(
            @Parameter(description = "Page number") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size
    ) {
        checkAdmin();
        return adminService.getAllSchedules(page, size);
    }

    @Operation(summary = "Create new schedule")
    @PostMapping("/schedules")
    public Result<Object> createSchedule(@Valid @RequestBody CreateScheduleDTO scheduleDTO) {
        checkAdmin();
        Object schedule = adminService.createSchedule(scheduleDTO);
        return Result.success("Schedule created successfully", schedule);
    }

    @Operation(summary = "Delete schedule")
    @DeleteMapping("/schedules/{scheduleId}")
    public Result<Void> deleteSchedule(@PathVariable Long scheduleId) {
        checkAdmin();
        adminService.deleteSchedule(scheduleId);
        return Result.success("Schedule deleted successfully", null);
    }

    @Operation(summary = "Update schedule status")
    @PutMapping("/schedules/{scheduleId}/status")
    public Result<Void> updateScheduleStatus(
            @PathVariable Long scheduleId,
            @RequestParam Integer status
    ) {
        checkAdmin();
        adminService.updateScheduleStatus(scheduleId, status);
        return Result.success("Schedule status updated", null);
    }

    // ==================== Review Management ====================

    @Operation(summary = "Delete review")
    @DeleteMapping("/reviews/{reviewId}")
    public Result<Void> deleteReview(@PathVariable Long reviewId) {
        checkAdmin();
        adminService.deleteReview(reviewId);
        return Result.success("Review deleted successfully", null);
    }

    @Operation(summary = "Update review status")
    @PutMapping("/reviews/{reviewId}/status")
    public Result<Void> updateReviewStatus(
            @PathVariable Long reviewId,
            @RequestParam Integer status
    ) {
        checkAdmin();
        adminService.updateReviewStatus(reviewId, status);
        return Result.success("Review status updated", null);
    }

    // ==================== Order Management ====================

    @Operation(summary = "Get all orders")
    @GetMapping("/orders")
    public Page<Order> getOrders(
            @Parameter(description = "Page number") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") Integer size
    ) {
        checkAdmin();
        return orderMapper.selectPage(
                new Page<>(page, size),
                new LambdaQueryWrapper<Order>().orderByDesc(Order::getCreateTime)
        );
    }
}
