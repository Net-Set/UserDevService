package com.somil.deploymentportal.controller;

import com.somil.deploymentportal.domain.ServiceRequest;
import com.somil.deploymentportal.service.ProvisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ProvisionService provisionService;

    @PostMapping
    public String registerService(@RequestBody ServiceRequest request) {
        provisionService.provision(request);
        return "Service provisioning started for: " + request.getServiceName();
    }
}