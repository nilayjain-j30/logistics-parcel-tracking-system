package com.logistics.logistics.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.logistics.logistics.model.Hub;

import java.util.Collection;

@Repository
public interface HubRepository extends JpaRepository<Hub, Long> {

    boolean existsByHubCode(String hubCode);

    boolean existsByHubCodeAndIdNot(String hubCode, Long id);

    long countByActiveTrue();

    Collection<Hub> findByActiveTrue();
}