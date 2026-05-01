package com.jobportal.service;

import com.jobportal.entity.Application;
import com.jobportal.entity.User;
import com.jobportal.repository.ApplicationRepository;
import com.jobportal.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserRepository userRepository;

    public Application applyJob(Application application){

        List<Application> existingList =
                applicationRepository.findByUserIdAndJobId(
                        application.getUserId(),
                        application.getJobId()
                );

        if (!existingList.isEmpty()){
            return null; //Applied already
        }
        application.setStatus("APPLIED");
        return applicationRepository.save(application);
    }

    public List<Application> getUserApplications(Long userId){
        return applicationRepository.findByUserId(userId);
    }

    public List<Application> getApplicationsByJob(Long jobId){
        return applicationRepository.findByJobId(jobId);
    }

    public void updateStatus(Long id, String status){
        Application app = applicationRepository.findById(id).orElse(null);
        if (app != null){
            app.setStatus(status);
            applicationRepository.save(app);

            User user = userRepository.findById(app.getUserId()).orElse(null);

            if (user != null){
                emailService.sendEmail(
                        user.getEmail(),
                        "Application Status Updated",
                        "Your application status is now: " + status
                );
            }
        }
    }
}
