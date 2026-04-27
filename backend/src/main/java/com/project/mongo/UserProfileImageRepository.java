package com.project.mongo;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface UserProfileImageRepository extends MongoRepository<UserProfileImageDocument, String> {

    Optional<UserProfileImageDocument> findByUserId(String userId);
}
