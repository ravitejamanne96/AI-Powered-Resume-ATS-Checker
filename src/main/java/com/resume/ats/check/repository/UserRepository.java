package com.resume.ats.check.repository;

import com.resume.ats.check.models.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {}
