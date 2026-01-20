package com.crio.rentvideo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.crio.rentvideo.dto.RentalResponse;
import com.crio.rentvideo.model.User;
import com.crio.rentvideo.repository.UserRepository;
import com.crio.rentvideo.service.RentalService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;
    private final UserRepository userRepository;

    @PostMapping("/videos/{videoId}/rent")
    public ResponseEntity<RentalResponse> rentVideo(
            @PathVariable String videoId,
            @AuthenticationPrincipal UserDetails userDetails) {
        String userId = getUserId(userDetails);
        RentalResponse response = rentalService.rentVideo(userId, videoId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/videos/{videoId}/return")
    public ResponseEntity<RentalResponse> returnVideo(
            @PathVariable String videoId,
            @AuthenticationPrincipal UserDetails userDetails) {
        String userId = getUserId(userDetails);
        RentalResponse response = rentalService.returnVideo(userId, videoId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/rentals")
    public ResponseEntity<List<RentalResponse>> getUserRentals(
            @AuthenticationPrincipal UserDetails userDetails) {
        String userId = getUserId(userDetails);
        List<RentalResponse> rentals = rentalService.getUserRentals(userId);
        return ResponseEntity.ok(rentals);
    }

    @GetMapping("/rentals/active")
    public ResponseEntity<List<RentalResponse>> getUserActiveRentals(
            @AuthenticationPrincipal UserDetails userDetails) {
        String userId = getUserId(userDetails);
        List<RentalResponse> rentals = rentalService.getUserActiveRentals(userId);
        return ResponseEntity.ok(rentals);
    }

    private String getUserId(UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }
}
