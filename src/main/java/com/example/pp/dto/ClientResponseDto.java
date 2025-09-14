package com.example.pp.dto;

import lombok.*;

import java.time.LocalDate;

@Data
@AllArgsConstructor @NoArgsConstructor
public class ClientResponseDto {
    private Long id;
    private String fullName;
    private String phone;
    private LocalDate birthday;
    private Boolean messageSend;
}