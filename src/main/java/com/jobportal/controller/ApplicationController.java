package com.jobportal.controller;

import com.jobportal.entity.Application;
import com.jobportal.entity.User;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.EmailService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class ApplicationController {

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private EmailService emailService;

    @PostMapping("/apply")
    public String applyJob(@RequestParam Long jobId,
                           @RequestParam("file") MultipartFile file,
                           HttpSession session) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();

        try {
            String uploadDir = System.getProperty("user.dir") + "/uploads/";
            File uploadPath = new File(uploadDir);

            if (!uploadPath.exists()) {
                uploadPath.mkdirs();
            }

            file.transferTo(new File(uploadDir + fileName));

        } catch (Exception e) {
            e.printStackTrace();
        }

        Application application = new Application();
        application.setJobId(jobId);
        application.setUserId(user.getId());
        application.setResume(fileName);

        applicationService.applyJob(application);

        emailService.sendEmail(
                user.getEmail(),
                "Job Application Submitted",
                "You have successfully applied for job ID: "+jobId
        );

        return "redirect:/candidate/applications";
    }

    @GetMapping("/candidate/applications")
    public String myApplications(HttpSession session, Model model) {

        User user = (User) session.getAttribute("loggedInUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("applications",
                applicationService.getUserApplications(user.getId()));

        return "candidate/applications";
    }

    @GetMapping("/admin/applicants/{jobId}")
    public String viewApplicants(@PathVariable Long jobId, Model model){

        model.addAttribute("applications",applicationService.getApplicationsByJob(jobId));
        return "admin/applicants";
    }

    @GetMapping("/admin/update-status/{id}/{status}")
    public String updateStatus(@PathVariable Long id,
                               @PathVariable String status){
        applicationService.updateStatus(id,status);
        return "redirect:/admin/jobs";
    }

    @GetMapping("/admin/download/{fileName}")
    @ResponseBody
    public ResponseEntity<Resource> downloadResume(@PathVariable String fileName) throws IOException {

        if (fileName == null || fileName.equals("null")) {
            return ResponseEntity.badRequest().body(null);
        }

        String path = System.getProperty("user.dir") + "/uploads/" + fileName;
        Path filePath = Paths.get(path);

        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

}
