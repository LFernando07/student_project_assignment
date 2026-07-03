package com.sock377.sockproject.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sock377.sockproject.model.Project;
import com.sock377.sockproject.repository.ProjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@CrossOrigin(origins = "${SPRING_ORIGINS:*}")
@RequestMapping("/projects")
@Tag(name = "Projects API", description = "Endpoints for managing the projects catalog")
public class ProjectController {
  @Autowired
  private ProjectRepository projectRepository;

  @GetMapping("/")
  @Operation(summary = "Get all projects", description = "Retrieves a list of all available projects in the system")
  public ResponseEntity<List<Project>> getAllProjects() {
    List<Project> projects = projectRepository.findAll();
    return ResponseEntity.ok(projects);
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get a project by ID", description = "Retrieves a single project using its numeric ID")
  public ResponseEntity<Project> getProject(@PathVariable int id) {
    return ResponseEntity.of(projectRepository.findById(id));
  }

  @PostMapping("/")
  @Operation(summary = "Create a project", description = "Adds a new project to the catalog")
  public ResponseEntity<Project> createProject(@RequestBody Project projectDetails) {
    Project savedProject = projectRepository.save(projectDetails);
    return ResponseEntity.status(HttpStatus.CREATED).body(savedProject);
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update a project", description = "Updates details of an existing project by ID")
  public ResponseEntity<Project> updateProject(@PathVariable int id, @RequestBody Project projectDetails) {
    Project project = projectRepository.findById(id).orElseThrow();
    project.setName(projectDetails.getName());

    return ResponseEntity.ok(projectRepository.save(project));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a project", description = "Deletes a project by ID and clears its student assignments")
  public ResponseEntity<String> deleteProject(@PathVariable int id) {
    Project project = projectRepository.findById(id).orElseThrow();
    projectRepository.deleteFromStudentProjectByProjectId(id);
    projectRepository.delete(project);
    return ResponseEntity.ok("Project deleted successfully");
  }
}
