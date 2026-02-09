package com.education.portal.repository;

import com.education.portal.model.Course;
import com.education.portal.model.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByTeacher(User teacher);
    List<Course> findByStudentsContaining(User student);

    @Query("SELECT DISTINCT c FROM Course c LEFT JOIN FETCH c.teacher LEFT JOIN FETCH c.students WHERE c.id = :id")
    Optional<Course> findByIdWithRelations(@Param("id") Long id);

    @Query("SELECT DISTINCT c FROM Course c JOIN FETCH c.teacher JOIN c.students s WHERE s.id = :studentId")
    List<Course> findCoursesByStudentId(@Param("studentId") Long studentId);

    // Прямой запрос для проверки записи студента на курс
    @Query("SELECT COUNT(cs) > 0 FROM Course c JOIN c.students cs WHERE c.id = :courseId AND cs.id = :studentId")
    boolean isStudentEnrolledInCourse(@Param("courseId") Long courseId, @Param("studentId") Long studentId);

    // Получить список студентов курса напрямую
    @Query("SELECT s FROM Course c JOIN c.students s WHERE c.id = :courseId")
    List<User> findStudentsByCourseId(@Param("courseId") Long courseId);

    // Прямое удаление записи студента из курса
    @Modifying
    @Transactional
    @Query(value = "DELETE FROM course_students WHERE course_id = :courseId AND student_id = :studentId", nativeQuery = true)
    void removeStudentFromCourse(@Param("courseId") Long courseId, @Param("studentId") Long studentId);
}
