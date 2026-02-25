package com.example.sahil.SignDocs.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SchedulerService {

    private final SigningRequestService signingRequestService;

    @Scheduled(fixedRate = 600000) // every 10 minutes
    public void expireSigningRequests() {
        signingRequestService.expireOldRequests();
    }
}
