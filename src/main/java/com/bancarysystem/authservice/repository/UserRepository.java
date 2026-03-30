package com.bancarysystem.authservice.repository;

import com.bancarysystem.authservice.document.UserDocument;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface UserRepository
        extends ReactiveMongoRepository<UserDocument, String> {

  Mono<UserDocument> findByUsername(String username);

  Mono<UserDocument> findByEmail(String email);

  Mono<Boolean> existsByUsername(String username);

  Mono<Boolean> existsByEmail(String email);
}