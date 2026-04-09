package org.fangzy.dto;


import lombok.Data;

@Data
public class RegisterRequest {

    private String username;

    private String email;

    private String  verCode;

    private String password;
}
