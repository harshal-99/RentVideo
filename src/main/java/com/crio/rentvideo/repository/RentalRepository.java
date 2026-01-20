package com.crio.rentvideo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.crio.rentvideo.model.Rental;
import com.crio.rentvideo.model.RentalStatus;

@Repository
public interface RentalRepository extends MongoRepository<Rental, String> {

    List<Rental> findByUserId(String userId);

    List<Rental> findByUserIdAndStatus(String userId, RentalStatus status);

    long countByUserIdAndStatus(String userId, RentalStatus status);

    Optional<Rental> findByUserIdAndVideoIdAndStatus(String userId, String videoId, RentalStatus status);

    boolean existsByUserIdAndVideoIdAndStatus(String userId, String videoId, RentalStatus status);
}
