package com.rental_api.ServiceBooking.Controller;

import com.rental_api.ServiceBooking.Dto.Response.ApiResponse;
import com.rental_api.ServiceBooking.Dto.Response.SubjectResponseDto;
import com.rental_api.ServiceBooking.Repository.SubjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/subjects")
@RequiredArgsConstructor
@Tag(name = "Subjects", description = "Public subject lookup endpoints")
public class SubjectController {

    private final SubjectRepository subjectRepository;

    @GetMapping
    @Operation(summary = "Get all available subjects")
    public ResponseEntity<ApiResponse<List<SubjectResponseDto>>> getAllSubjects() {
        List<SubjectResponseDto> subjects = subjectRepository.findAll().stream()
                .map(s -> new SubjectResponseDto(s.getId(), s.getName()))
                .toList();
        return ResponseEntity.ok(ApiResponse.success(subjects));
    }
}
