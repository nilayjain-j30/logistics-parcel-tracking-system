
package com.logistics.logistics.service;

import java.util.List;

import com.logistics.logistics.dto.HubRequest;
import com.logistics.logistics.dto.HubResponse;

public interface HubService {

    HubResponse createHub(HubRequest request);

    // Get all hubs
    List<HubResponse> getAllHubs();

    // Get only active hubs
    List<HubResponse> getActiveHubs();

    HubResponse getHubById(Long id);

    HubResponse updateHub(Long id, HubRequest request);

    void deactivateHub(Long id);
}
