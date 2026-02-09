package com.education.portal.service;

import com.education.portal.model.Course;
import com.education.portal.model.User;
import com.education.portal.repository.CourseRepository;
import com.education.portal.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseService {
    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;

    public Course createCourse(String title, String description, User teacher) {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setTeacher(teacher);
        return courseRepository.save(course);
    }

    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    public Optional<Course> findById(Long id) {
        return courseRepository.findById(id);
    }

    public Optional<Course> findByIdWithRelations(Long id) {
        return courseRepository.findByIdWithRelations(id);
    }

    public List<Course> getCoursesByTeacher(User teacher) {
        return courseRepository.findByTeacher(teacher);
    }

    public List<Course> getCoursesByStudent(User student) {
        if (student == null || student.getId() == null) {
            return List.of();
        }
        try {
            List<Course> courses = courseRepository.findCoursesByStudentId(student.getId());
            return courses != null ? courses : List.of();
        } catch (Exception e) {
            e.printStackTrace();
            try {
                return courseRepository.findByStudentsContaining(student);
            } catch (Exception e2) {
                e2.printStackTrace();
                return List.of();
            }
        }
    }

    public void enrollStudent(Course course, User student) {
        Course managedCourse = courseRepository.findByIdWithRelations(course.getId())
                .orElseThrow(() -> new RuntimeException("Курс не найден"));
        
        User managedStudent = userRepository.findById(student.getId())
                .orElseThrow(() -> new RuntimeException("Студент не найден"));
        
        boolean alreadyEnrolled = managedCourse.getStudents().stream()
                .anyMatch(s -> s.getId().equals(managedStudent.getId()));
        
        if (!alreadyEnrolled) {
            managedCourse.getStudents().add(managedStudent);
            courseRepository.save(managedCourse);
            entityManager.flush();
        }
    }

    public void unenrollStudent(Course course, User student) {
        if (course == null || student == null || course.getId() == null || student.getId() == null) {
            throw new RuntimeException("Курс или студент не указаны");
        }
        
        // Проверяем, что студент действительно записан
        if (!isStudentEnrolled(course, student)) {
            return; // Уже не записан, ничего не делаем
        }
        
        // Используем прямой SQL запрос для удаления из join таблицы
        courseRepository.removeStudentFromCourse(course.getId(), student.getId());
        entityManager.flush();
    }

    public boolean isStudentEnrolled(Course course, User student) {
        if (course == null || student == null || course.getId() == null || student.getId() == null) {
            return false;
        }
        // Прямой запрос в БД для проверки записи
        return courseRepository.isStudentEnrolledInCourse(course.getId(), student.getId());
    }

    public List<User> getEnrolledStudents(Long courseId) {
        return courseRepository.findStudentsByCourseId(courseId);
    }

    public Course updateCourse(Long id, String title, String description) {
        Optional<Course> courseOpt = findById(id);
        if (courseOpt.isPresent()) {
            Course course = courseOpt.get();
            course.setTitle(title);
            course.setDescription(description);
            return courseRepository.save(course);
        }
        return null;
    }

    public void deleteCourse(Long id) {
        courseRepository.deleteById(id);
    }

    public int getStudentCount(Long courseId) {
        return courseRepository.findStudentsByCourseId(courseId).size();
    }
}
