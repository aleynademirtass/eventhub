package com.eventhub.backend.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MekanResponse {

    private Long id;
    private String name;
    private String city;
    private String address;
    private Integer capacity;
}