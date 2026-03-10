package com.movie.service;

import com.movie.domain.vo.CinemaVO;

import java.util.List;

/**
 * Cinema Service Interface
 */
public interface CinemaService {

    /**
     * Get all cinemas
     */
    List<CinemaVO> getAllCinemas();

    /**
     * Get cinema by ID
     */
    CinemaVO getCinemaById(Long cinemaId);

    /**
     * Search cinemas by keyword
     */
    List<CinemaVO> searchCinemas(String keyword);
}
