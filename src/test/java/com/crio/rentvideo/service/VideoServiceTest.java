package com.crio.rentvideo.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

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

import com.crio.rentvideo.dto.VideoRequest;
import com.crio.rentvideo.dto.VideoResponse;
import com.crio.rentvideo.exception.ResourceNotFoundException;
import com.crio.rentvideo.model.Video;
import com.crio.rentvideo.repository.VideoRepository;

@ExtendWith(MockitoExtension.class)
class VideoServiceTest {

    @Mock
    private VideoRepository videoRepository;

    @InjectMocks
    private VideoService videoService;

    private Video testVideo;
    private VideoRequest videoRequest;

    @BeforeEach
    void setUp() {
        testVideo = Video.builder()
                .id("video123")
                .title("The Matrix")
                .director("Wachowskis")
                .genre("Sci-Fi")
                .availabilityStatus(true)
                .build();

        videoRequest = VideoRequest.builder()
                .title("The Matrix")
                .director("Wachowskis")
                .genre("Sci-Fi")
                .availabilityStatus(true)
                .build();
    }

    @Test
    @DisplayName("Should return all videos")
    void getAllVideos_Success() {
        Video video2 = Video.builder()
                .id("video456")
                .title("Inception")
                .director("Christopher Nolan")
                .genre("Sci-Fi")
                .availabilityStatus(true)
                .build();

        when(videoRepository.findAll()).thenReturn(Arrays.asList(testVideo, video2));

        List<VideoResponse> responses = videoService.getAllVideos();

        assertEquals(2, responses.size());
        assertEquals("The Matrix", responses.get(0).getTitle());
        assertEquals("Inception", responses.get(1).getTitle());
    }

    @Test
    @DisplayName("Should return empty list when no videos")
    void getAllVideos_Empty() {
        when(videoRepository.findAll()).thenReturn(List.of());

        List<VideoResponse> responses = videoService.getAllVideos();

        assertTrue(responses.isEmpty());
    }

    @Test
    @DisplayName("Should return video by ID")
    void getVideoById_Success() {
        when(videoRepository.findById("video123")).thenReturn(Optional.of(testVideo));

        VideoResponse response = videoService.getVideoById("video123");

        assertNotNull(response);
        assertEquals("video123", response.getId());
        assertEquals("The Matrix", response.getTitle());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when video not found")
    void getVideoById_NotFound() {
        when(videoRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            videoService.getVideoById("nonexistent");
        });
    }

    @Test
    @DisplayName("Should create video successfully")
    void createVideo_Success() {
        when(videoRepository.save(any(Video.class))).thenReturn(testVideo);

        VideoResponse response = videoService.createVideo(videoRequest);

        assertNotNull(response);
        assertEquals("The Matrix", response.getTitle());
        assertEquals("Wachowskis", response.getDirector());
        assertEquals("Sci-Fi", response.getGenre());
        assertTrue(response.getAvailabilityStatus());

        verify(videoRepository).save(any(Video.class));
    }

    @Test
    @DisplayName("Should create video with default availability status when not specified")
    void createVideo_DefaultAvailability() {
        videoRequest.setAvailabilityStatus(null);
        when(videoRepository.save(any(Video.class))).thenReturn(testVideo);

        VideoResponse response = videoService.createVideo(videoRequest);

        assertNotNull(response);
        verify(videoRepository).save(any(Video.class));
    }

    @Test
    @DisplayName("Should update video successfully")
    void updateVideo_Success() {
        VideoRequest updateRequest = VideoRequest.builder()
                .title("The Matrix Reloaded")
                .director("Wachowskis")
                .genre("Sci-Fi")
                .availabilityStatus(false)
                .build();

        Video updatedVideo = Video.builder()
                .id("video123")
                .title("The Matrix Reloaded")
                .director("Wachowskis")
                .genre("Sci-Fi")
                .availabilityStatus(false)
                .build();

        when(videoRepository.findById("video123")).thenReturn(Optional.of(testVideo));
        when(videoRepository.save(any(Video.class))).thenReturn(updatedVideo);

        VideoResponse response = videoService.updateVideo("video123", updateRequest);

        assertEquals("The Matrix Reloaded", response.getTitle());
        assertFalse(response.getAvailabilityStatus());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when updating non-existent video")
    void updateVideo_NotFound() {
        when(videoRepository.findById("nonexistent")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            videoService.updateVideo("nonexistent", videoRequest);
        });

        verify(videoRepository, never()).save(any(Video.class));
    }

    @Test
    @DisplayName("Should delete video successfully")
    void deleteVideo_Success() {
        when(videoRepository.existsById("video123")).thenReturn(true);
        doNothing().when(videoRepository).deleteById("video123");

        assertDoesNotThrow(() -> videoService.deleteVideo("video123"));

        verify(videoRepository).deleteById("video123");
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when deleting non-existent video")
    void deleteVideo_NotFound() {
        when(videoRepository.existsById("nonexistent")).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> {
            videoService.deleteVideo("nonexistent");
        });

        verify(videoRepository, never()).deleteById(anyString());
    }
}
