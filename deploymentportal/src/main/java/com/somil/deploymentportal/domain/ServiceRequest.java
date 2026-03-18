package com.somil.deploymentportal.domain;

import lombok.Data;

@Data
public class ServiceRequest {
    private String serviceName;
    private String teamName;
    private String repoUrl;
}