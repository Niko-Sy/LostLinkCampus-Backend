package com.example.lostfound.common;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {
    private Long id;
    private String username;
    private String nickname;
    private String role;
}
