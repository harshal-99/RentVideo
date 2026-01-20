package com.crio.rentvideo.dto;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.crio.rentvideo.model.Role;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class ValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @Test
    @DisplayName("UserRegistrationRequest should pass validation with valid data")
    void userRegistrationRequest_Valid() {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("test@example.com")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .role(Role.CUSTOMER)
                .build();

        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("UserRegistrationRequest should fail validation with blank email")
    void userRegistrationRequest_BlankEmail() {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .build();

        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Email is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("UserRegistrationRequest should fail validation with null email")
    void userRegistrationRequest_NullEmail() {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email(null)
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .build();

        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Email is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("UserRegistrationRequest should fail validation with invalid email format")
    void userRegistrationRequest_InvalidEmailFormat() {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("invalid-email")
                .password("password123")
                .firstName("John")
                .lastName("Doe")
                .build();

        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Invalid email format", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("UserRegistrationRequest should fail validation with blank password")
    void userRegistrationRequest_BlankPassword() {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("test@example.com")
                .password("")
                .firstName("John")
                .lastName("Doe")
                .build();

        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        // Blank password should trigger @NotBlank validation
        assertFalse(violations.isEmpty());
        boolean hasPasswordViolation = violations.stream()
                .anyMatch(v -> v.getPropertyPath().toString().equals("password") 
                        && v.getMessage().contains("Password"));
        assertTrue(hasPasswordViolation, "Should have password validation error");
    }

    @Test
    @DisplayName("UserRegistrationRequest should fail validation with short password")
    void userRegistrationRequest_ShortPassword() {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("test@example.com")
                .password("12345")
                .firstName("John")
                .lastName("Doe")
                .build();

        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Password must be at least 6 characters", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("UserRegistrationRequest should fail validation with blank firstName")
    void userRegistrationRequest_BlankFirstName() {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("test@example.com")
                .password("password123")
                .firstName("")
                .lastName("Doe")
                .build();

        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("First name is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("UserRegistrationRequest should fail validation with blank lastName")
    void userRegistrationRequest_BlankLastName() {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("test@example.com")
                .password("password123")
                .firstName("John")
                .lastName("")
                .build();

        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Last name is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("VideoRequest should pass validation with valid data")
    void videoRequest_Valid() {
        VideoRequest request = VideoRequest.builder()
                .title("The Matrix")
                .director("Wachowskis")
                .genre("Sci-Fi")
                .availabilityStatus(true)
                .build();

        Set<ConstraintViolation<VideoRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("VideoRequest should fail validation with blank title")
    void videoRequest_BlankTitle() {
        VideoRequest request = VideoRequest.builder()
                .title("")
                .director("Wachowskis")
                .genre("Sci-Fi")
                .build();

        Set<ConstraintViolation<VideoRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Title is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("VideoRequest should fail validation with null title")
    void videoRequest_NullTitle() {
        VideoRequest request = VideoRequest.builder()
                .title(null)
                .director("Wachowskis")
                .genre("Sci-Fi")
                .build();

        Set<ConstraintViolation<VideoRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Title is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("VideoRequest should fail validation with blank director")
    void videoRequest_BlankDirector() {
        VideoRequest request = VideoRequest.builder()
                .title("The Matrix")
                .director("")
                .genre("Sci-Fi")
                .build();

        Set<ConstraintViolation<VideoRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Director is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("VideoRequest should fail validation with blank genre")
    void videoRequest_BlankGenre() {
        VideoRequest request = VideoRequest.builder()
                .title("The Matrix")
                .director("Wachowskis")
                .genre("")
                .build();

        Set<ConstraintViolation<VideoRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Genre is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("LoginRequest should pass validation with valid data")
    void loginRequest_Valid() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("password123")
                .build();

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertTrue(violations.isEmpty());
    }

    @Test
    @DisplayName("LoginRequest should fail validation with blank email")
    void loginRequest_BlankEmail() {
        LoginRequest request = LoginRequest.builder()
                .email("")
                .password("password123")
                .build();

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Email is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("LoginRequest should fail validation with null email")
    void loginRequest_NullEmail() {
        LoginRequest request = LoginRequest.builder()
                .email(null)
                .password("password123")
                .build();

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Email is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("LoginRequest should fail validation with invalid email format")
    void loginRequest_InvalidEmailFormat() {
        LoginRequest request = LoginRequest.builder()
                .email("invalid-email")
                .password("password123")
                .build();

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Invalid email format", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("LoginRequest should fail validation with blank password")
    void loginRequest_BlankPassword() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password("")
                .build();

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Password is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("LoginRequest should fail validation with null password")
    void loginRequest_NullPassword() {
        LoginRequest request = LoginRequest.builder()
                .email("test@example.com")
                .password(null)
                .build();

        Set<ConstraintViolation<LoginRequest>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("Password is required", violations.iterator().next().getMessage());
    }

    @Test
    @DisplayName("Multiple validation errors should be reported")
    void multipleValidationErrors() {
        UserRegistrationRequest request = UserRegistrationRequest.builder()
                .email("")
                .password("123")
                .firstName("")
                .lastName("")
                .build();

        Set<ConstraintViolation<UserRegistrationRequest>> violations = validator.validate(request);

        assertEquals(4, violations.size());
    }
}
