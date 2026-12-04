package com.rental_api.ServiceBooking.Dto.Response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatContactResponse {
    private Long id;
    private String fullname;
    private String email;
    private String avatarUrl;
    private List<String> roles;
    private boolean online;
}
