package com.movie.domain.vo;

import lombok.Data;

/**
 * Cinema VO
 */
@Data
public class CinemaVO {
    private Long id;
    private String name;
    private String address;
    private String phone;
    private String facilities;
}
