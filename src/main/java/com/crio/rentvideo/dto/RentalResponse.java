package com.crio.rentvideo.dto;

import java.time.LocalDateTime;

import com.crio.rentvideo.model.RentalStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalResponse {

    private String id;
    private String videoId;
    private String videoTitle;
    private LocalDateTime rentedAt;
    private LocalDateTime returnedAt;
    private RentalStatus status;
}
