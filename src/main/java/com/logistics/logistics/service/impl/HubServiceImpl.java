
package com.logistics.logistics.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.logistics.logistics.dto.HubRequest;
import com.logistics.logistics.dto.HubResponse;
import com.logistics.logistics.exception.DuplicateResourceException;
import com.logistics.logistics.exception.ResourceNotFoundException;
import com.logistics.logistics.model.Hub;
import com.logistics.logistics.repository.HubRepository;
import com.logistics.logistics.service.HubService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HubServiceImpl implements HubService {

    private final HubRepository hubRepository;

    @Override
    public HubResponse createHub(HubRequest request) {

        if (hubRepository.existsByHubCode(request.getHubCode())) {
            throw new DuplicateResourceException(
                    "Hub already exists with code: " + request.getHubCode()
            );
        }

        Hub hub = Hub.builder()
                .hubName(request.getHubName())
                .hubCode(request.getHubCode())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .build();

        Hub savedHub = hubRepository.save(hub);

        return mapToResponse(savedHub);
    }

    @Override
    public List<HubResponse> getAllHubs() {

        return hubRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get only active hubs
    @Override
    public List<HubResponse> getActiveHubs() {

        return hubRepository.findByActiveTrue()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public HubResponse getHubById(Long id) {

        Hub hub = findHubById(id);

        return mapToResponse(hub);
    }

    @Override
    public HubResponse updateHub(Long id, HubRequest request) {

        Hub hub = findHubById(id);

        if (hubRepository.existsByHubCodeAndIdNot(
                request.getHubCode(), id)) {

            throw new DuplicateResourceException(
                    "Hub code is already used by another hub"
            );
        }

        hub.setHubName(request.getHubName());
        hub.setHubCode(request.getHubCode());
        hub.setAddress(request.getAddress());
        hub.setCity(request.getCity());
        hub.setState(request.getState());

        Hub updatedHub = hubRepository.save(hub);

        return mapToResponse(updatedHub);
    }

    @Override
    public void deactivateHub(Long id) {

        Hub hub = findHubById(id);

        hub.setActive(false);

        hubRepository.save(hub);
    }

    private Hub findHubById(Long id) {

        return hubRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Hub not found with ID: " + id
                        )
                );
    }

    private HubResponse mapToResponse(Hub hub) {

        return HubResponse.builder()
                .id(hub.getId())
                .hubName(hub.getHubName())
                .hubCode(hub.getHubCode())
                .address(hub.getAddress())
                .city(hub.getCity())
                .state(hub.getState())
                .active(hub.isActive())
                .createdAt(hub.getCreatedAt())
                .build();
    }
}
