package com.crio.rentvideo.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Document(collection = "rentals")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@CompoundIndex(name = "user_status_idx", def = "{'userId': 1, 'status': 1}")
public class Rental {

    @Id
    private String id;

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotBlank(message = "Video ID is required")
    private String videoId;

    @NotNull
    @Builder.Default
    private LocalDateTime rentedAt = LocalDateTime.now();

    private LocalDateTime returnedAt;

    @NotNull
    @Builder.Default
    private RentalStatus status = RentalStatus.ACTIVE;
}
