package com.inventry.dto;

import lombok.Data;

@Data //  Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class UpdateWarehouseRequestDto {

    private String name;     //  Updated name of the warehouse
    //private String code;     //  Updated short code/reference for the warehouse - commented as code auto generating
    private String location; //  Updated physical location/address
    private String city;     //  Updated city where the warehouse is located
    private String state;    //  Updated state where the warehouse is located
}
