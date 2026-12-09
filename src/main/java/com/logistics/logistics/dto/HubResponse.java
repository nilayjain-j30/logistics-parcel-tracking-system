package com.logistics.logistics.dto;

import java.time.LocalDateTime;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class HubResponse {

    private Long id;
    private String hubName;
    private String hubCode;
    private String address;
    private String city;
    private String state;
    private boolean active;
    private LocalDateTime createdAt;
}