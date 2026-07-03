package com.sock377.sockproject.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sock377.sockproject.model.Student;

@Repository
public interface StudentRepository extends JpaRepository<Student, Integer> {

}
