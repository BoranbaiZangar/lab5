package com.example.lab5.repository;
import com.example.lab5.model.Courses;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CoursesRepository extends JpaRepository<Courses, Long> {}