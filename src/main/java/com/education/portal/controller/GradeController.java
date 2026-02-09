package com.education.portal.controller;

import com.education.portal.model.Course;
import com.education.portal.model.Grade;
import com.education.portal.model.User;
import com.education.portal.service.CourseService;
import com.education.portal.service.GradeService;
import com.education.portal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/grades")
public class GradeController {
    @Autowired
    private GradeService gradeService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @GetMapping("/course/{courseId}")
    public String courseGrades(@PathVariable Long courseId, Model model) {
        Optional<Course> courseOpt = courseService.findByIdWithRelations(courseId);
        if (courseOpt.isEmpty()) {
            return "redirect:/courses";
        }

        Course course = courseOpt.get();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        boolean isTeacher = course.getTeacher().getId().equals(user.getId());
        if (!isTeacher) {
            return "redirect:/courses/" + courseId;
        }

        List<Grade> grades = gradeService.getGradesByCourseId(courseId);
        List<User> students = courseService.getEnrolledStudents(courseId);
        
        model.addAttribute("course", course);
        model.addAttribute("grades", grades);
        model.addAttribute("students", students);
        return "course-grades";
    }

    @GetMapping("/student/{studentId}")
    public String studentGrades(@PathVariable Long studentId, Model model) {
        Optional<User> studentOpt = userService.findById(studentId);
        if (studentOpt.isEmpty()) {
            return "redirect:/courses";
        }

        User student = studentOpt.get();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        if (!user.getId().equals(studentId) && user.getRole() != User.Role.TEACHER) {
            return "redirect:/courses";
        }

        List<Grade> grades = gradeService.getGradesByStudentId(studentId);
        model.addAttribute("student", student);
        model.addAttribute("grades", grades);
        model.addAttribute("user", user);
        return "student-grades";
    }

    @GetMapping("/create")
    public String createGradeForm(@RequestParam Long courseId, @RequestParam Long studentId, Model model) {
        Optional<Course> courseOpt = courseService.findByIdWithRelations(courseId);
        Optional<User> studentOpt = userService.findById(studentId);

        if (courseOpt.isEmpty() || studentOpt.isEmpty()) {
            return "redirect:/courses";
        }

        Course course = courseOpt.get();
        User student = studentOpt.get();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null || !course.getTeacher().getId().equals(user.getId())) {
            return "redirect:/courses";
        }

        if (!courseService.isStudentEnrolled(course, student)) {
            return "redirect:/courses/" + courseId;
        }

        model.addAttribute("course", course);
        model.addAttribute("student", student);
        return "create-grade";
    }

    @PostMapping("/create")
    public String createGrade(@RequestParam Long courseId,
                              @RequestParam Long studentId,
                              @RequestParam Integer score,
                              @RequestParam String assignmentName,
                              @RequestParam(required = false) String comment) {
        Optional<Course> courseOpt = courseService.findByIdWithRelations(courseId);
        Optional<User> studentOpt = userService.findById(studentId);

        if (courseOpt.isPresent() && studentOpt.isPresent()) {
            Course course = courseOpt.get();
            User student = studentOpt.get();
            gradeService.createGrade(course, student, score, comment != null ? comment : "", assignmentName);
            return "redirect:/grades/course/" + courseId;
        }

        return "redirect:/courses";
    }

    @GetMapping("/{id}/edit")
    public String editGradeForm(@PathVariable Long id, Model model) {
        Optional<Grade> gradeOpt = gradeService.findById(id);
        if (gradeOpt.isEmpty()) {
            return "redirect:/courses";
        }

        Grade grade = gradeOpt.get();
        Course course = grade.getCourse();

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null || !course.getTeacher().getId().equals(user.getId())) {
            return "redirect:/courses";
        }

        model.addAttribute("grade", grade);
        model.addAttribute("course", course);
        model.addAttribute("student", grade.getStudent());
        return "edit-grade";
    }

    @PostMapping("/{id}/edit")
    public String updateGrade(@PathVariable Long id,
                             @RequestParam Integer score,
                             @RequestParam String assignmentName,
                             @RequestParam(required = false) String comment) {
        Optional<Grade> gradeOpt = gradeService.findById(id);
        if (gradeOpt.isPresent()) {
            Grade grade = gradeOpt.get();
            Course course = grade.getCourse();

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userService.findByUsername(username).orElse(null);

            if (user != null && course.getTeacher().getId().equals(user.getId())) {
                gradeService.updateGrade(id, score, comment != null ? comment : "", assignmentName);
                return "redirect:/grades/course/" + course.getId();
            }
        }

        return "redirect:/courses";
    }

    @PostMapping("/{id}/delete")
    public String deleteGrade(@PathVariable Long id) {
        Optional<Grade> gradeOpt = gradeService.findById(id);
        if (gradeOpt.isPresent()) {
            Grade grade = gradeOpt.get();
            Course course = grade.getCourse();

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            User user = userService.findByUsername(username).orElse(null);

            if (user != null && course.getTeacher().getId().equals(user.getId())) {
                Long courseId = course.getId();
                gradeService.deleteGrade(id);
                return "redirect:/grades/course/" + courseId;
            }
        }

        return "redirect:/courses";
    }
}
