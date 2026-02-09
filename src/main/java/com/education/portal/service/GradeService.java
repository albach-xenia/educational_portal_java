package com.education.portal.service;

import com.education.portal.model.Course;
import com.education.portal.model.Grade;
import com.education.portal.model.User;
import com.education.portal.repository.GradeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GradeService {
    @Autowired
    private GradeRepository gradeRepository;

    public Grade createGrade(Course course, User student, Integer score, String comment, String assignmentName) {
        Grade grade = new Grade();
        grade.setCourse(course);
        grade.setStudent(student);
        grade.setScore(score);
        grade.setComment(comment);
        grade.setAssignmentName(assignmentName);
        return gradeRepository.save(grade);
    }

    public List<Grade> getGradesByCourse(Course course) {
        return gradeRepository.findByCourse(course);
    }

    public List<Grade> getGradesByCourseId(Long courseId) {
        return gradeRepository.findByCourseId(courseId);
    }

    public List<Grade> getGradesByStudent(User student) {
        return gradeRepository.findByStudent(student);
    }

    public List<Grade> getGradesByStudentId(Long studentId) {
        return gradeRepository.findByStudentId(studentId);
    }

    public List<Grade> getGradesByCourseAndStudent(Course course, User student) {
        return gradeRepository.findByCourseAndStudent(course, student);
    }

    public Optional<Grade> findById(Long id) {
        return gradeRepository.findById(id);
    }

    public Grade updateGrade(Long id, Integer score, String comment, String assignmentName) {
        Optional<Grade> gradeOpt = findById(id);
        if (gradeOpt.isPresent()) {
            Grade grade = gradeOpt.get();
            grade.setScore(score);
            grade.setComment(comment);
            grade.setAssignmentName(assignmentName);
            return gradeRepository.save(grade);
        }
        return null;
    }

    public void deleteGrade(Long id) {
        gradeRepository.deleteById(id);
    }

    public Double getAverageGradeByCourseId(Long courseId) {
        List<Grade> grades = getGradesByCourseId(courseId);
        if (grades.isEmpty()) {
            return null;
        }
        return grades.stream()
                .mapToInt(Grade::getScore)
                .average()
                .orElse(0.0);
    }

    public Double getAverageGradeByStudentId(Long studentId) {
        List<Grade> grades = getGradesByStudentId(studentId);
        if (grades.isEmpty()) {
            return null;
        }
        return grades.stream()
                .mapToInt(Grade::getScore)
                .average()
                .orElse(0.0);
    }
}
