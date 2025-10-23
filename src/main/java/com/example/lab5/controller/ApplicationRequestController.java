package com.example.lab5.controller;

import com.example.lab5.model.ApplicationRequest;
import com.example.lab5.model.Operators;
import com.example.lab5.repository.ApplicationRequestRepository;
import com.example.lab5.repository.OperatorsRepository;
import com.example.lab5.repository.CoursesRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/requests")
public class ApplicationRequestController {

    private final ApplicationRequestRepository requestRepo;
    private final OperatorsRepository operatorsRepo;
    private final CoursesRepository coursesRepo;

    public ApplicationRequestController(ApplicationRequestRepository requestRepo,
                                        OperatorsRepository operatorsRepo,
                                        CoursesRepository coursesRepo) {
        this.requestRepo = requestRepo;
        this.operatorsRepo = operatorsRepo;
        this.coursesRepo = coursesRepo;
    }

    @GetMapping
    public List<ApplicationRequest> all() {
        return requestRepo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApplicationRequest> get(@PathVariable Long id) {
        return requestRepo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApplicationRequest> create(@RequestBody ApplicationRequest r) {
        if (r.getCourse() != null && r.getCourse().getId() != null) {
            Optional.ofNullable(coursesRepo.findById(r.getCourse().getId()).orElse(null))
                    .ifPresent(r::setCourse);
        }
        r.setHandled(false);
        return ResponseEntity.ok(requestRepo.save(r));
    }

    @PostMapping("/{id}/assign")
    public ResponseEntity<?> assignOperators(@PathVariable Long id, @RequestBody List<Long> operatorIds) {
        return requestRepo.findById(id).map(req -> {
            if (req.isHandled()) {
                return ResponseEntity.badRequest().body("This request is already handled.");
            }
            List<Operators> ops = operatorsRepo.findAllById(operatorIds);
            req.getOperators().addAll(ops);
            req.setHandled(true);
            requestRepo.save(req);
            return ResponseEntity.ok(req);
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}/operators/{operatorId}")
    public ResponseEntity<?> removeOperator(@PathVariable Long id, @PathVariable Long operatorId) {
        return requestRepo.findById(id).map(req -> {
            req.getOperators().removeIf(o -> o.getId().equals(operatorId));
            requestRepo.save(req);
            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }
}