package com.time.approvalworkflow.repository;

import com.time.approvalworkflow.model.Role;
import com.time.approvalworkflow.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends MongoRepository<User, String> {

    List<User> findByRoleAndActiveTrue(Role role);
}
