package com.learnflow.dto;

import com.learnflow.model.User;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String role;
    private LocalDateTime createdAt;

    public UserDto(User u) {
        this.id = u.getId();
        this.name = u.getName();
        this.email = u.getEmail();
        this.role = u.getRole().name();
        this.createdAt = u.getCreatedAt();
    }
}
