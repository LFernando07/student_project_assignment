package com.sock377.sockproject.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.expression.ExpressionException;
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
import com.sock377.sockproject.model.Student;
import com.sock377.sockproject.repository.StudentRepository;
import com.sock377.sockproject.repository.ProjectRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@CrossOrigin(origins = "${SPRING_ORIGINS:*}")
@RequestMapping("/students")
@Tag(name = "Students API", description = "Endpoints for student profiles, project assignments, and algorithm operations")
public class StudentController {
  private static int maxProjectsPerStudent = 3;

  @Autowired
  private StudentRepository studentRepository;
  @Autowired
  private ProjectRepository projectRepository;

  @GetMapping("/")
  @Operation(summary = "Get all students", description = "Retrieves a list of all registered student profiles with their averages and assigned projects")
  public ResponseEntity<List<Student>> getAllStudents() {
    List<Student> students = studentRepository.findAll();
    return ResponseEntity.ok(students);
  }

  public Student retrieveStudentById(int id) {
    return studentRepository.findById(id).orElseThrow(
        () -> new ExpressionException("Student with id " + id + " is not Found !"));
  }

  public Project retrieveProjectById(int id) {
    return projectRepository.findById(id).orElseThrow(
        () -> new ExpressionException("Project with id " + id + " is not Found !"));
  }

  @GetMapping("/{id}")
  @Operation(summary = "Get a student by ID", description = "Retrieves details of a single student using their numeric ID")
  public ResponseEntity<Student> getStudentById(@PathVariable int id) {
    return ResponseEntity.of(studentRepository.findById(id));
  }

  @PostMapping("/")
  @Operation(summary = "Create a student", description = "Creates a new student record with empty projects")
  public ResponseEntity<Student> createStudent(@RequestBody Student studentDetails) {
    Student savedStudent = studentRepository.save(studentDetails);
    return ResponseEntity.status(HttpStatus.CREATED).body(savedStudent);
  }

  @PutMapping("/{id}")
  @Operation(summary = "Update a student", description = "Updates details of an existing student by ID")
  public ResponseEntity<Student> updateStudent(@PathVariable int id, @RequestBody Student studentDetails) {
    Student student = retrieveStudentById(id);
    student.setName(studentDetails.getName());
    student.setAverage(studentDetails.getAverage());
    return ResponseEntity.ok(studentRepository.save(student));
  }

  @DeleteMapping("/{id}")
  @Operation(summary = "Delete a student", description = "Deletes a student record by ID and frees up assigned projects")
  public ResponseEntity<String> deleteStudent(@PathVariable int id) {
    Student student = retrieveStudentById(id);
    studentRepository.delete(student);
    return ResponseEntity.ok("Student deleted successfully");
  }

  // Metodo para saber el maximo de proyectos que puede tener un estudiante
  @GetMapping("/max-projects")
  @Operation(summary = "Get maximum projects config", description = "Returns the max number of projects a student can pick")
  public ResponseEntity<Integer> getMaxProjects() {
    return ResponseEntity.ok(maxProjectsPerStudent);
  }

  @PutMapping("/max-projects")
  @Operation(summary = "Update maximum projects config", description = "Sets a new maximum project limit per student")
  public ResponseEntity<Integer> updateMaxProjects(@RequestBody int newMaxProjects) {
    maxProjectsPerStudent = newMaxProjects;
    return ResponseEntity.ok(maxProjectsPerStudent);
  }

  @PostMapping("/{studentId}/projects/{projectId}")
  @Operation(summary = "Add project to student", description = "Assigns a specific project to a student (if limits permit)")
  public ResponseEntity<Student> addProjectToStudent(@PathVariable int studentId, @PathVariable int projectId) {
    Student student = retrieveStudentById(studentId);
    Project project = retrieveProjectById(projectId);

    for (Project p : student.getProjects()) {
      if (p.getId() == projectId) {
        return ResponseEntity.status(400).body(student);
      }
    }
    if (student.getProjects().size() >= maxProjectsPerStudent) {
      return ResponseEntity.badRequest().body(student);
    }

    student.getProjects().add(project);
    studentRepository.save(student);

    return ResponseEntity.status(HttpStatus.CREATED).body(studentRepository.save(student));
  }

  @DeleteMapping("/{studentId}/projects/{projectId}")
  @Operation(summary = "Remove project from student", description = "Unassigns a project from a student's profile")
  public ResponseEntity<Student> removeProjectFromStudent(@PathVariable int studentId, @PathVariable int projectId) {
    Student student = retrieveStudentById(studentId);
    Project project = retrieveProjectById(projectId);

    student.getProjects().remove(project);
    return ResponseEntity.ok(studentRepository.save(student));
  }

  // Endpoint para obtener los proyectos disponibles para un estudiante específico
  // (es decir, los proyectos que no están asociados con el estudiante)
  @GetMapping("/{studentId}/available-projects")
  @Operation(summary = "Get available projects for student", description = "Returns projects not currently assigned to this student")
  public ResponseEntity<List<Project>> getAvailableProjectsForStudent(@PathVariable int studentId) {
    Student student = retrieveStudentById(studentId);
    List<Project> availableProjects = new ArrayList<Project>();
    if (student.getProjects().size() >= maxProjectsPerStudent) {
      return ResponseEntity.ok(availableProjects); // Retorna una lista vacía si el estudiante ya tiene el máximo de
                                                   // proyectos
    }
    List<Project> allProjects = projectRepository.findAll();
    availableProjects = allProjects.stream()
        .filter(project -> !student.getProjects().contains(project))
        .toList();

    return ResponseEntity.ok(availableProjects);
  }

  @GetMapping("/assignment")
  @Operation(summary = "Execute assignment algorithm", description = "Runs the priority assignment algorithm by student average and returns matched list")
  public ResponseEntity<HashMap<String, String>> assingProjectToStudent() {
    HashMap<String, String> assignList = new HashMap<String, String>();
    HashSet<Integer> projectsIds = projectRepository.findAll()
        .stream()
        .map(Project::getId)
        .collect(Collectors.toCollection(HashSet::new));
    List<Student> students = studentRepository.findAll();

    students.sort((Student s1, Student s2) -> Double.compare(s2.getAverage(), s1.getAverage()));
    for (Student student : students) {
      for (Project p : student.getProjects()) {
        if (projectsIds.contains(p.getId())) {
          assignList.put(student.getName(), p.getName());
          projectsIds.remove(p.getId());
          break;
        }
      }
    }
    return ResponseEntity.ok(assignList);
  }
}

