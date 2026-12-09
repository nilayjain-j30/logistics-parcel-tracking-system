package com.logistics.logistics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class HubRequest {

    @NotBlank(message = "Hub name is required")
    private String hubName;

    @NotBlank(message = "Hub code is required")
    private String hubCode;

    @NotBlank(message = "Address is required")
    private String address;

    @NotBlank(message = "City is required")
    private String city;

    @NotBlank(message = "State is required")
    private String state;
}