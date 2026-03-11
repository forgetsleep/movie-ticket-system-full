package com.movie;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Movie Ticket System Application
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("com.movie.mapper")
public class MovieTicketApplication {
    public static void main(String[] args) {
        SpringApplication.run(MovieTicketApplication.class, args);
        System.out.println("""

                ========================================
                   Movie Ticket System Started Successfully!
                   API Doc: http://localhost:8080/api/doc.html
                ========================================
                """);
    }
}
