package com.time.approvalworkflow.repository;

import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    List<User> findByRoleAndActiveTrue(Role role);

    Optional<User> findByEmail(String email);
}
