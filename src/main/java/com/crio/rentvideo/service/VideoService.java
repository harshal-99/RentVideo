package com.crio.rentvideo.service;

import org.springframework.stereotype.Service;

import com.crio.rentvideo.dto.VideoRequest;
import com.crio.rentvideo.dto.VideoResponse;
import com.crio.rentvideo.exception.ResourceNotFoundException;
import com.crio.rentvideo.model.Video;
import com.crio.rentvideo.repository.VideoRepository;

import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VideoService {

    private final VideoRepository videoRepository;

    public List<VideoResponse> getAllVideos() {
        return videoRepository.findAll().stream()
                .map(this::mapToVideoResponse)
                .toList();
    }

    public List<VideoResponse> getAvailableVideos() {
        return videoRepository.findByAvailabilityStatus(true).stream()
                .map(this::mapToVideoResponse)
                .toList();
    }

    public VideoResponse getVideoById(String id) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        return mapToVideoResponse(video);
    }

    public Video findVideoEntityById(String id) {
        return videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
    }

    public VideoResponse createVideo(VideoRequest request) {
        Video video = Video.builder()
                .title(request.getTitle())
                .director(request.getDirector())
                .genre(request.getGenre())
                .availabilityStatus(request.getAvailabilityStatus() != null ? request.getAvailabilityStatus() : true)
                .build();

        Video savedVideo = videoRepository.save(video);
        return mapToVideoResponse(savedVideo);
    }

    public VideoResponse updateVideo(String id, VideoRequest request) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));

        video.setTitle(request.getTitle());
        video.setDirector(request.getDirector());
        video.setGenre(request.getGenre());
        if (request.getAvailabilityStatus() != null) {
            video.setAvailabilityStatus(request.getAvailabilityStatus());
        }

        Video updatedVideo = videoRepository.save(video);
        return mapToVideoResponse(updatedVideo);
    }

    public void deleteVideo(String id) {
        if (!videoRepository.existsById(id)) {
            throw new ResourceNotFoundException("Video not found with id: " + id);
        }
        videoRepository.deleteById(id);
    }

    public void updateAvailabilityStatus(String id, boolean available) {
        Video video = videoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Video not found with id: " + id));
        video.setAvailabilityStatus(available);
        videoRepository.save(video);
    }

    public VideoResponse mapToVideoResponse(Video video) {
        return VideoResponse.builder()
                .id(video.getId())
                .title(video.getTitle())
                .director(video.getDirector())
                .genre(video.getGenre())
                .availabilityStatus(video.getAvailabilityStatus())
                .build();
    }
}
