package com.sock377.sockproject.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.sock377.sockproject.model.Project;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Integer> {
  @Modifying
  @Transactional
  // No podemos eliminar un projecto que tenga estudiantes asociados, por lo que
  // necesitamos un método para verificar si un proyecto tiene estudiantes
  // asociados antes de eliminarlo.
  @Query(value = "DELETE FROM STUDENT_PROJECT WHERE PROJECT_ID = ?1", nativeQuery = true)
  public void deleteFromStudentProjectByProjectId(Integer projectId);

}
