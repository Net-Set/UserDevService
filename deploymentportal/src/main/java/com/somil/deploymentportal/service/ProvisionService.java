package com.somil.deploymentportal.service;

import com.somil.deploymentportal.domain.ServiceRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileWriter;

@Service
@Slf4j
public class ProvisionService {

    public void provision(ServiceRequest request) {

        log.info("Starting provisioning for {}", request.getServiceName());

        // 1. Generate Terraform vars file
        generateTerraformVars(request);

        // 2. Run Terraform
        runCommand("terraform init", "terraform/");
        runCommand("terraform apply -auto-approve", "terraform/");

        // 3. Generate K8s manifest
        generateK8sYaml(request);

        // 4. Generate pipeline YAML
        generatePipelineYaml(request);
    }

    private void generateTerraformVars(ServiceRequest req) {
        try (FileWriter writer = new FileWriter("terraform/terraform.tfvars")) {
            writer.write("service_name=\"" + req.getServiceName() + "\"\n");
            writer.write("team_name=\"" + req.getTeamName() + "\"\n");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void generateK8sYaml(ServiceRequest req) {
        try (FileWriter writer = new FileWriter("templates/" + req.getServiceName() + "-deployment.yaml")) {

            writer.write("""
apiVersion: apps/v1
kind: Deployment
metadata:
  name: %s
spec:
  replicas: 2
  selector:
    matchLabels:
      app: %s
  template:
    metadata:
      labels:
        app: %s
    spec:
      containers:
        - name: %s
          image: <ECR_IMAGE>
          ports:
            - containerPort: 8080
""".formatted(req.getServiceName(), req.getServiceName(), req.getServiceName(), req.getServiceName()));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void generatePipelineYaml(ServiceRequest req) {
        try (FileWriter writer = new FileWriter("templates/" + req.getServiceName() + "-pipeline.yaml")) {

            writer.write("""
pipeline:
  stages:
    - build
    - deploy

build:
  script:
    - mvn clean package

deploy:
  script:
    - kubectl apply -f deployment.yaml
""");

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void runCommand(String command, String dir) {
        try {
            ProcessBuilder builder = new ProcessBuilder(command.split(" "));
            builder.directory(new File(dir));
            builder.inheritIO();
            Process process = builder.start();
            process.waitFor();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}