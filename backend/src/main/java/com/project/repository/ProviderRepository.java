package com.project.repository;

import com.project.entity.Provider;
import com.project.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProviderRepository extends JpaRepository<Provider, Long> {

    Optional<Provider> findByUser(User user);

    Optional<Provider> findByUserId(Long userId);

    List<Provider> findAllByOrderByIdAsc();
}
