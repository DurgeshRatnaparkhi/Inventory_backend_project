package com.inventry.dto;

import lombok.Data;

@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class OtpRequest {

    private String email; //  Email of the user requesting OTP verification
    private String otp;   //  OTP code entered by the user for verification
}
