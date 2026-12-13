package com.time.approvalworkflowjwt.repository;

import com.time.approvalworkflowjwt.model.RevokedToken;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RevokedTokenRepository extends MongoRepository<RevokedToken, String> {
}
