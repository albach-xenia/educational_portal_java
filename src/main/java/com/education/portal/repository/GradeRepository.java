package com.education.portal.repository;

import com.education.portal.model.Course;
import com.education.portal.model.Grade;
import com.education.portal.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByCourseAndStudent(Course course, User student);
    
    List<Grade> findByCourse(Course course);
    
    List<Grade> findByStudent(User student);

    @EntityGraph(attributePaths = {"course", "student", "course.teacher"})
    @Query("SELECT g FROM Grade g WHERE g.course.id = :courseId")
    List<Grade> findByCourseId(@Param("courseId") Long courseId);

    @Query("SELECT DISTINCT g FROM Grade g LEFT JOIN FETCH g.course c LEFT JOIN FETCH c.teacher LEFT JOIN FETCH g.student WHERE g.student.id = :studentId")
    List<Grade> findByStudentId(@Param("studentId") Long studentId);
}
