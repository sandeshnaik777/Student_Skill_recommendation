package com.skillrec.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String username;
    private String careerGoal;
    private String interests;
    private String educationLevel;
}
