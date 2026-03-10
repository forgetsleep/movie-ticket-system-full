package com.movie.controller;

import com.movie.domain.vo.CinemaVO;
import com.movie.service.CinemaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Cinema Controller
 */
@Tag(name = "Cinema Management", description = "Cinema query APIs")
@RestController
@RequestMapping("/cinemas")
@RequiredArgsConstructor
public class CinemaController {

    private final CinemaService cinemaService;

    /**
     * Get all cinemas
     */
    @Operation(summary = "Get all cinemas")
    @GetMapping
    public List<CinemaVO> getAllCinemas() {
        return cinemaService.getAllCinemas();
    }

    /**
     * Get cinema by ID
     */
    @Operation(summary = "Get cinema by ID")
    @GetMapping("/{id}")
    public CinemaVO getCinemaById(
            @Parameter(description = "Cinema ID") @PathVariable("id") Long id
    ) {
        return cinemaService.getCinemaById(id);
    }

    /**
     * Search cinemas
     */
    @Operation(summary = "Search cinemas by keyword")
    @GetMapping("/search")
    public List<CinemaVO> searchCinemas(
            @Parameter(description = "Search keyword") @RequestParam String keyword
    ) {
        return cinemaService.searchCinemas(keyword);
    }
}
