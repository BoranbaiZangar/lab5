package com.example.lab5.controller;

import com.example.lab5.model.ApplicationRequest;
import com.example.lab5.model.Courses;
import com.example.lab5.model.Operators;
import com.example.lab5.repository.ApplicationRequestRepository;
import com.example.lab5.repository.CoursesRepository;
import com.example.lab5.repository.OperatorsRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class WebController {

    private final ApplicationRequestRepository requestRepo;
    private final CoursesRepository coursesRepo;
    private final OperatorsRepository operatorsRepo;

    public WebController(ApplicationRequestRepository requestRepo, CoursesRepository coursesRepo, OperatorsRepository operatorsRepo) {
        this.requestRepo = requestRepo;
        this.coursesRepo = coursesRepo;
        this.operatorsRepo = operatorsRepo;
    }

    @GetMapping({"/","/requests"})
    public String index(Model model) {
        model.addAttribute("requests", requestRepo.findAll());
        return "requests/index";
    }

    @GetMapping("/requests/add")
    public String addForm(Model model) {
        model.addAttribute("courses", coursesRepo.findAll());
        model.addAttribute("request", new ApplicationRequest());
        return "requests/add";
    }

    @PostMapping("/requests/add")
    public String create(ApplicationRequest request, RedirectAttributes ra) {
        if (request.getCourse() != null && request.getCourse().getId()!=null) {
            coursesRepo.findById(request.getCourse().getId()).ifPresent(request::setCourse);
        }
        request.setHandled(false);
        requestRepo.save(request);
        ra.addFlashAttribute("message","Заявка добавлена");
        return "redirect:/requests";
    }

    @GetMapping("/requests/{id}/process")
    public String processForm(@PathVariable Long id, Model model) {
        ApplicationRequest req = requestRepo.findById(id).orElse(null);
        if (req==null) return "redirect:/requests";
        model.addAttribute("request", req);
        model.addAttribute("operators", operatorsRepo.findAll());
        return "requests/process";
    }

    @PostMapping("/requests/{id}/assign")
    public String assignOperators(@PathVariable Long id, @RequestParam(required=false) List<Long> operatorIds, RedirectAttributes ra) {
        ApplicationRequest req = requestRepo.findById(id).orElse(null);
        if (req==null) return "redirect:/requests";
        if (req.isHandled()) {
            ra.addFlashAttribute("error","Заявка уже обработана");
            return "redirect:/requests";
        }
        if (operatorIds!=null) {
            List<Operators> ops = operatorsRepo.findAllById(operatorIds);
            req.getOperators().addAll(ops);
        }
        req.setHandled(true);
        requestRepo.save(req);
        ra.addFlashAttribute("message","Операторы назначены");
        return "redirect:/requests";
    }

    @GetMapping("/operators")
    public String operators(Model model) {
        model.addAttribute("operators", operatorsRepo.findAll());
        return "operators/index";
    }

    @GetMapping("/courses")
    public String courses(Model model) {
        model.addAttribute("courses", coursesRepo.findAll());
        return "courses/index";
    }
}