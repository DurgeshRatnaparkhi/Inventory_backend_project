package com.inventry.dto;

import lombok.Data;

@Data //  Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class EmailRequest {

    private String email; //  Email address provided by the user for actions like sending OTP or password reset
}
