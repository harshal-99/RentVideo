package com.crio.rentvideo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.crio.rentvideo.dto.RentalResponse;
import com.crio.rentvideo.exception.BadRequestException;
import com.crio.rentvideo.exception.ResourceNotFoundException;
import com.crio.rentvideo.model.Rental;
import com.crio.rentvideo.model.RentalStatus;
import com.crio.rentvideo.model.Video;
import com.crio.rentvideo.repository.RentalRepository;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private VideoService videoService;

    @InjectMocks
    private RentalService rentalService;

    private Video testVideo;
    private Rental testRental;
    private String userId = "user123";
    private String videoId = "video123";

    @BeforeEach
    void setUp() {
        testVideo = Video.builder()
                .id(videoId)
                .title("The Matrix")
                .director("Wachowskis")
                .genre("Sci-Fi")
                .availabilityStatus(true)
                .build();

        testRental = Rental.builder()
                .id("rental123")
                .userId(userId)
                .videoId(videoId)
                .rentedAt(LocalDateTime.now())
                .status(RentalStatus.ACTIVE)
                .build();
    }

    @Test
    @DisplayName("Should rent video successfully")
    void rentVideo_Success() {
        when(rentalRepository.countByUserIdAndStatus(userId, RentalStatus.ACTIVE)).thenReturn(0L);
        when(videoService.findVideoEntityById(videoId)).thenReturn(testVideo);
        when(rentalRepository.existsByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE))
                .thenReturn(false);
        when(rentalRepository.save(any(Rental.class))).thenReturn(testRental);
        doNothing().when(videoService).updateAvailabilityStatus(videoId, false);

        RentalResponse response = rentalService.rentVideo(userId, videoId);

        assertNotNull(response);
        assertEquals("rental123", response.getId());
        assertEquals(videoId, response.getVideoId());
        assertEquals("The Matrix", response.getVideoTitle());
        assertEquals(RentalStatus.ACTIVE, response.getStatus());
        assertNotNull(response.getRentedAt());

        verify(rentalRepository).countByUserIdAndStatus(userId, RentalStatus.ACTIVE);
        verify(videoService).findVideoEntityById(videoId);
        verify(rentalRepository).existsByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE);
        verify(rentalRepository).save(any(Rental.class));
        verify(videoService).updateAvailabilityStatus(videoId, false);
    }

    @Test
    @DisplayName("Should throw BadRequestException when max active rentals reached")
    void rentVideo_MaxRentalsReached() {
        when(rentalRepository.countByUserIdAndStatus(userId, RentalStatus.ACTIVE)).thenReturn(2L);

        assertThrows(BadRequestException.class, () -> {
            rentalService.rentVideo(userId, videoId);
        });

        verify(rentalRepository).countByUserIdAndStatus(userId, RentalStatus.ACTIVE);
        verify(videoService, never()).findVideoEntityById(anyString());
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when video is not available")
    void rentVideo_VideoNotAvailable() {
        testVideo.setAvailabilityStatus(false);

        when(rentalRepository.countByUserIdAndStatus(userId, RentalStatus.ACTIVE)).thenReturn(0L);
        when(videoService.findVideoEntityById(videoId)).thenReturn(testVideo);

        assertThrows(BadRequestException.class, () -> {
            rentalService.rentVideo(userId, videoId);
        });

        verify(rentalRepository).countByUserIdAndStatus(userId, RentalStatus.ACTIVE);
        verify(videoService).findVideoEntityById(videoId);
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    @DisplayName("Should throw BadRequestException when user already has video rented")
    void rentVideo_AlreadyRented() {
        when(rentalRepository.countByUserIdAndStatus(userId, RentalStatus.ACTIVE)).thenReturn(0L);
        when(videoService.findVideoEntityById(videoId)).thenReturn(testVideo);
        when(rentalRepository.existsByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE))
                .thenReturn(true);

        assertThrows(BadRequestException.class, () -> {
            rentalService.rentVideo(userId, videoId);
        });

        verify(rentalRepository).countByUserIdAndStatus(userId, RentalStatus.ACTIVE);
        verify(videoService).findVideoEntityById(videoId);
        verify(rentalRepository).existsByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE);
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when video does not exist")
    void rentVideo_VideoNotFound() {
        when(rentalRepository.countByUserIdAndStatus(userId, RentalStatus.ACTIVE)).thenReturn(0L);
        when(videoService.findVideoEntityById(videoId))
                .thenThrow(new ResourceNotFoundException("Video not found with id: " + videoId));

        assertThrows(ResourceNotFoundException.class, () -> {
            rentalService.rentVideo(userId, videoId);
        });

        verify(rentalRepository).countByUserIdAndStatus(userId, RentalStatus.ACTIVE);
        verify(videoService).findVideoEntityById(videoId);
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    @DisplayName("Should return video successfully")
    void returnVideo_Success() {
        LocalDateTime returnedAt = LocalDateTime.now();
        testRental.setReturnedAt(returnedAt);
        testRental.setStatus(RentalStatus.RETURNED);

        when(rentalRepository.findByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE))
                .thenReturn(Optional.of(testRental));
        when(rentalRepository.save(any(Rental.class))).thenReturn(testRental);
        doNothing().when(videoService).updateAvailabilityStatus(videoId, true);
        when(videoService.findVideoEntityById(videoId)).thenReturn(testVideo);

        RentalResponse response = rentalService.returnVideo(userId, videoId);

        assertNotNull(response);
        assertEquals(RentalStatus.RETURNED, response.getStatus());
        assertNotNull(response.getReturnedAt());

        verify(rentalRepository).findByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE);
        verify(rentalRepository).save(any(Rental.class));
        verify(videoService).updateAvailabilityStatus(videoId, true);
        verify(videoService).findVideoEntityById(videoId);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when no active rental found")
    void returnVideo_NoActiveRental() {
        when(rentalRepository.findByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            rentalService.returnVideo(userId, videoId);
        });

        verify(rentalRepository).findByUserIdAndVideoIdAndStatus(userId, videoId, RentalStatus.ACTIVE);
        verify(rentalRepository, never()).save(any(Rental.class));
        verify(videoService, never()).updateAvailabilityStatus(anyString(), anyBoolean());
    }

    @Test
    @DisplayName("Should get user rentals successfully")
    void getUserRentals_Success() {
        Rental rental2 = Rental.builder()
                .id("rental456")
                .userId(userId)
                .videoId("video456")
                .rentedAt(LocalDateTime.now())
                .status(RentalStatus.RETURNED)
                .returnedAt(LocalDateTime.now())
                .build();

        Video video2 = Video.builder()
                .id("video456")
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .build();

        when(rentalRepository.findByUserId(userId)).thenReturn(Arrays.asList(testRental, rental2));
        when(videoService.findVideoEntityById(videoId)).thenReturn(testVideo);
        when(videoService.findVideoEntityById("video456")).thenReturn(video2);

        List<RentalResponse> responses = rentalService.getUserRentals(userId);

        assertEquals(2, responses.size());
        assertEquals("The Matrix", responses.get(0).getVideoTitle());
        assertEquals("Inception", responses.get(1).getVideoTitle());
        assertEquals(RentalStatus.ACTIVE, responses.get(0).getStatus());
        assertEquals(RentalStatus.RETURNED, responses.get(1).getStatus());

        verify(rentalRepository).findByUserId(userId);
        verify(videoService, times(2)).findVideoEntityById(anyString());
    }

    @Test
    @DisplayName("Should return empty list when user has no rentals")
    void getUserRentals_Empty() {
        when(rentalRepository.findByUserId(userId)).thenReturn(List.of());

        List<RentalResponse> responses = rentalService.getUserRentals(userId);

        assertTrue(responses.isEmpty());
        verify(rentalRepository).findByUserId(userId);
        verify(videoService, never()).findVideoEntityById(anyString());
    }

    @Test
    @DisplayName("Should get user active rentals successfully")
    void getUserActiveRentals_Success() {
        Rental rental2 = Rental.builder()
                .id("rental456")
                .userId(userId)
                .videoId("video456")
                .rentedAt(LocalDateTime.now())
                .status(RentalStatus.ACTIVE)
                .build();

        Video video2 = Video.builder()
                .id("video456")
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .build();

        when(rentalRepository.findByUserIdAndStatus(userId, RentalStatus.ACTIVE))
                .thenReturn(Arrays.asList(testRental, rental2));
        when(videoService.findVideoEntityById(videoId)).thenReturn(testVideo);
        when(videoService.findVideoEntityById("video456")).thenReturn(video2);

        List<RentalResponse> responses = rentalService.getUserActiveRentals(userId);

        assertEquals(2, responses.size());
        assertEquals(RentalStatus.ACTIVE, responses.get(0).getStatus());
        assertEquals(RentalStatus.ACTIVE, responses.get(1).getStatus());

        verify(rentalRepository).findByUserIdAndStatus(userId, RentalStatus.ACTIVE);
        verify(videoService, times(2)).findVideoEntityById(anyString());
    }

    @Test
    @DisplayName("Should return empty list when user has no active rentals")
    void getUserActiveRentals_Empty() {
        when(rentalRepository.findByUserIdAndStatus(userId, RentalStatus.ACTIVE))
                .thenReturn(List.of());

        List<RentalResponse> responses = rentalService.getUserActiveRentals(userId);

        assertTrue(responses.isEmpty());
        verify(rentalRepository).findByUserIdAndStatus(userId, RentalStatus.ACTIVE);
        verify(videoService, never()).findVideoEntityById(anyString());
    }
}
