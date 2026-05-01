package com.jobportal.controller;

import com.jobportal.entity.Job;
import com.jobportal.service.JobService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class JobController {

    @Autowired
    private JobService jobService;

//    Admin : show add job page
        @GetMapping("/admin/add-job")
    public String addJobPage(Model model){
        model.addAttribute("job",new Job());
        return"admin/add-job";
    }

//    Admin : save job
    @PostMapping("/admin/save-job")
    public String saveJob(@ModelAttribute Job job){
        jobService.saveJob(job);
        return "redirect:/admin/jobs";
    }

//    Admin : view all jobs
    @GetMapping("/admin/jobs")
    public String viewJobs(Model model){
        model.addAttribute("jobs",jobService.getAllJobs());
        return "admin/jobs";
    }

//    Candidate : view all jobs
    @GetMapping("/candidate/home")
    public String candidateHome(Model model){
        model.addAttribute("jobs",jobService.getAllJobs());
        return "candidate/home";
    }
}
