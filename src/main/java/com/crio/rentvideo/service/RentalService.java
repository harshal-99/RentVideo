package com.crio.rentvideo.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.crio.rentvideo.dto.RentalResponse;
import com.crio.rentvideo.exception.BadRequestException;
import com.crio.rentvideo.exception.ResourceNotFoundException;
import com.crio.rentvideo.model.Rental;
import com.crio.rentvideo.model.RentalStatus;
import com.crio.rentvideo.model.Video;
import com.crio.rentvideo.repository.RentalRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RentalService {

    private static final int MAX_ACTIVE_RENTALS = 2;

    private final RentalRepository rentalRepository;
    private final VideoService videoService;

    public RentalResponse rentVideo(String userId, String videoId) {
        // Check if user has reached max active rentals
        long activeRentals = rentalRepository.countByUserIdAndStatus(userId, RentalStatus.ACTIVE);
        if (activeRentals >= MAX_ACTIVE_RENTALS) {
            throw new BadRequestException("Maximum rental limit reached. You can only have " + MAX_ACTIVE_RENTALS + " active rentals.");
        }

        // Check if video exists
        Video video = videoService.findVideoEntityById(videoId);

        // Check if video is available
        if (!video.getAvailabilityStatus()) {
            throw new BadRequestException("Video is not available for rent: " + video.getTitle());
        }

        // Check if user already has this video rented
        if (rentalRepository.existsByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE)) {
            throw new BadRequestException("You have already rented this video.");
        }

        // Create rental
        Rental rental = Rental.builder()
                .userId(userId)
                .videoId(videoId)
                .rentedAt(LocalDateTime.now())
                .status(RentalStatus.ACTIVE)
                .build();

        Rental savedRental = rentalRepository.save(rental);

        // Update video availability
        videoService.updateAvailabilityStatus(videoId, false);

        return mapToRentalResponse(savedRental, video);
    }

    public RentalResponse returnVideo(String userId, String videoId) {
        // Find active rental for this user and video
        Rental rental = rentalRepository.findByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active rental found for this video."));

        // Update rental status
        rental.setStatus(RentalStatus.RETURNED);
        rental.setReturnedAt(LocalDateTime.now());
        Rental updatedRental = rentalRepository.save(rental);

        // Update video availability
        videoService.updateAvailabilityStatus(videoId, true);

        Video video = videoService.findVideoEntityById(videoId);
        return mapToRentalResponse(updatedRental, video);
    }

    public List<RentalResponse> getUserRentals(String userId) {
        List<Rental> rentals = rentalRepository.findByUserId(userId);
        return rentals.stream()
                .map(rental -> {
                    Video video = videoService.findVideoEntityById(rental.getVideoId());
                    return mapToRentalResponse(rental, video);
                })
                .toList();
    }

    public List<RentalResponse> getUserActiveRentals(String userId) {
        List<Rental> rentals = rentalRepository.findByUserIdAndStatus(userId, RentalStatus.ACTIVE);
        return rentals.stream()
                .map(rental -> {
                    Video video = videoService.findVideoEntityById(rental.getVideoId());
                    return mapToRentalResponse(rental, video);
                })
                .toList();
    }

    private RentalResponse mapToRentalResponse(Rental rental, Video video) {
        return RentalResponse.builder()
                .id(rental.getId())
                .videoId(rental.getVideoId())
                .videoTitle(video.getTitle())
                .rentedAt(rental.getRentedAt())
                .returnedAt(rental.getReturnedAt())
                .status(rental.getStatus())
                .build();
    }
}
