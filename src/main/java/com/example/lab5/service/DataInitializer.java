package com.example.lab5.service;
import com.example.lab5.model.Courses;
import com.example.lab5.model.Operators;
import com.example.lab5.model.ApplicationRequest;
import com.example.lab5.repository.CoursesRepository;
import com.example.lab5.repository.OperatorsRepository;
import com.example.lab5.repository.ApplicationRequestRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CoursesRepository coursesRepo;
    private final OperatorsRepository operatorsRepo;
    private final ApplicationRequestRepository requestRepo;

    public DataInitializer(CoursesRepository coursesRepo, OperatorsRepository operatorsRepo, ApplicationRequestRepository requestRepo) {
        this.coursesRepo = coursesRepo;
        this.operatorsRepo = operatorsRepo;
        this.requestRepo = requestRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        Courses c1 = new Courses("Java Basics", "Intro to Java", 100);
        Courses c2 = new Courses("Spring Boot", "Build REST APIs", 200);
        Courses c3 = new Courses("React", "Frontend development", 150);
        coursesRepo.save(c1);
        coursesRepo.save(c2);
        coursesRepo.save(c3);

        Operators o1 = new Operators("Ali", "Bek", "IT");
        Operators o2 = new Operators("Mira", "Zhan", "Marketing");
        Operators o3 = new Operators("Dana", "Rai", "Praja");
        operatorsRepo.save(o1);
        operatorsRepo.save(o2);
        operatorsRepo.save(o3);

        ApplicationRequest r1 = new ApplicationRequest("Samat", "Need info", "+77001234567", c1);
        requestRepo.save(r1);
    }
}