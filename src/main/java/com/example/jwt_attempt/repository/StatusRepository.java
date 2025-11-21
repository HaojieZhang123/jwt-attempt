package com.example.jwt_attempt.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.jwt_attempt.model.entity.Status;

@Repository
public interface StatusRepository extends JpaRepository<Status, Integer> {

}
