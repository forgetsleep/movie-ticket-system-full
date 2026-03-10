package com.movie.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.movie.common.utils.SecurityUtils;
import com.movie.domain.vo.MovieVO;
import com.movie.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Movie Controller
 */
@Tag(name = "Movie Management", description = "Movie query and management APIs")
@RestController
@RequestMapping("/movies")
@RequiredArgsConstructor
public class MovieController {

    private final MovieService movieService;

    /**
     * Get movie page with pagination
     */
    @Operation(summary = "Get movie page")
    @GetMapping
    public Page<MovieVO> getMoviePage(
            @Parameter(description = "Page number (default: 1)") @RequestParam(defaultValue = "1") Integer page,
            @Parameter(description = "Page size (default: 10)") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "Movie status (1: now showing, 2: coming soon, 3: discontinued)") @RequestParam(required = false) Integer status,
            @Parameter(description = "Search keyword") @RequestParam(required = false) String keyword
    ) {
        return movieService.getMoviePage(page, size, status, keyword);
    }

    /**
     * Get movie detail
     */
    @Operation(summary = "Get movie detail")
    @GetMapping("/{id}")
    public MovieVO getMovieDetail(
            @Parameter(description = "Movie ID") @PathVariable("id") Long id
    ) {
        // Record user view behavior
        Long userId = SecurityUtils.getCurrentUserId();
        movieService.recordViewBehavior(userId, id);

        return movieService.getMovieDetail(id);
    }

    /**
     * Get now showing movies
     */
    @Operation(summary = "Get now showing movies")
    @GetMapping("/now-showing")
    public List<MovieVO> getNowShowingMovies(
            @Parameter(description = "Limit (default: 10)") @RequestParam(defaultValue = "10") Integer limit
    ) {
        return movieService.getNowShowingMovies(limit);
    }

    /**
     * Get coming soon movies
     */
    @Operation(summary = "Get coming soon movies")
    @GetMapping("/coming-soon")
    public List<MovieVO> getComingSoonMovies(
            @Parameter(description = "Limit (default: 10)") @RequestParam(defaultValue = "10") Integer limit
    ) {
        return movieService.getComingSoonMovies(limit);
    }

    /**
     * Search movies
     */
    @Operation(summary = "Search movies by keyword")
    @GetMapping("/search")
    public List<MovieVO> searchMovies(
            @Parameter(description = "Search keyword") @RequestParam String keyword
    ) {
        return movieService.searchMovies(keyword);
    }
}
