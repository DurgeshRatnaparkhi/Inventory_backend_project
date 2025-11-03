package com.inventry.dto;

import lombok.Data;

@Data // Lombok annotation to generate getters, setters, toString, equals, and hashCode
public class CreateWarehouseRequestDto {

    private String name;     //  Name of the warehouse
    //private String code;     //  Unique code for the warehouse - commented as code auto generating
    private String location; //  Physical location/address of the warehouse
    private String city;     //  City where the warehouse is located
    private String state;    //  State where the warehouse is located
}
