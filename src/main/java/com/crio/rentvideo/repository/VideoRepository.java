package com.crio.rentvideo.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.crio.rentvideo.model.Video;

@Repository
public interface VideoRepository extends MongoRepository<Video, String> {

    List<Video> findByAvailabilityStatus(Boolean availabilityStatus);

    List<Video> findByGenre(String genre);

    List<Video> findByDirector(String director);
}
