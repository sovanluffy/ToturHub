package com.rental_api.ServiceBooking.Controller;

import com.rental_api.ServiceBooking.Dto.Response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/v1/bookings")
@Tag(name = "Bookings", description = "Booking endpoints for tutors and students")
public class BookingController {

    @GetMapping("/tutor/me")
    @Operation(summary = "Get bookings for the currently logged-in tutor")
    public ResponseEntity<ApiResponse<List<Object>>> getMyTutorBookings() {
        return ResponseEntity.ok(ApiResponse.success(Collections.emptyList()));
    }

    @GetMapping("/student/me")
    @Operation(summary = "Get bookings for the currently logged-in student")
    public ResponseEntity<ApiResponse<List<Object>>> getMyStudentBookings() {
        return ResponseEntity.ok(ApiResponse.success(Collections.emptyList()));
    }
}
