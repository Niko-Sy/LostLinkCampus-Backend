package com.example.lostfound.vo;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginVO {
    private String token;
    private UserInfoVO userInfo;
}
