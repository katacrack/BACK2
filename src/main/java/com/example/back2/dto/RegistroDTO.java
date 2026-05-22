package com.example.back2.dto;

import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class RegistroDTO {

    private String username;
    private String email;
    private String password;
    private String avatar;
}
