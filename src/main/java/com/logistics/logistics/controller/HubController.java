
package com.logistics.logistics.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.logistics.logistics.dto.HubRequest;
import com.logistics.logistics.dto.HubResponse;
import com.logistics.logistics.service.HubService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/hubs")
@RequiredArgsConstructor
public class HubController {

    private final HubService hubService;

    // Create hub
    @PostMapping
    public ResponseEntity<HubResponse> createHub(
            @Valid @RequestBody HubRequest request) {

        HubResponse response = hubService.createHub(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all hubs
    @GetMapping
    public ResponseEntity<List<HubResponse>> getAllHubs() {

        return ResponseEntity.ok(hubService.getAllHubs());
    }

    // Get only active hubs
    @GetMapping("/active")
    public ResponseEntity<List<HubResponse>> getActiveHubs() {

        return ResponseEntity.ok(hubService.getActiveHubs());
    }

    // Get hub by ID
    @GetMapping("/{id}")
    public ResponseEntity<HubResponse> getHubById(
            @PathVariable Long id) {

        return ResponseEntity.ok(hubService.getHubById(id));
    }

    // Update hub
    @PutMapping("/{id}")
    public ResponseEntity<HubResponse> updateHub(
            @PathVariable Long id,
            @Valid @RequestBody HubRequest request) {

        HubResponse response = hubService.updateHub(id, request);

        return ResponseEntity.ok(response);
    }

    // Deactivate hub
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<String> deactivateHub(
            @PathVariable Long id) {

        hubService.deactivateHub(id);

        return ResponseEntity.ok("Hub deactivated successfully");
    }
}
