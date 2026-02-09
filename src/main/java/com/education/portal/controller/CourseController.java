package com.education.portal.controller;

import com.education.portal.model.Course;
import com.education.portal.model.Lesson;
import com.education.portal.model.User;
import com.education.portal.service.CourseService;
import com.education.portal.service.GradeService;
import com.education.portal.service.LessonService;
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
@RequestMapping("/courses")
public class CourseController {
    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @Autowired
    private GradeService gradeService;

    @Autowired
    private LessonService lessonService;

    @GetMapping
    public String courses(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        List<Course> courses;
        if (user.getRole() == User.Role.TEACHER) {
            courses = courseService.getCoursesByTeacher(user);
        } else {
            courses = courseService.getCoursesByStudent(user);
        }

        model.addAttribute("courses", courses);
        model.addAttribute("user", user);
        return "courses";
    }

    @GetMapping("/all")
    public String allCourses(Model model) {
        model.addAttribute("courses", courseService.getAllCourses());
        return "all-courses";
    }

    @GetMapping("/{id}")
    public String courseDetails(@PathVariable Long id, Model model) {
        Optional<Course> courseOpt = courseService.findById(id);
        if (courseOpt.isEmpty()) {
            return "redirect:/courses";
        }

        Course course = courseOpt.get();
        List<Lesson> lessons = lessonService.getLessonsByCourseId(id);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        // Прямой запрос в БД для проверки записи
        boolean isEnrolled = user != null && courseService.isStudentEnrolled(course, user);
        boolean isTeacher = user != null && course.getTeacher() != null && course.getTeacher().getId().equals(user.getId());

        // Получаем студентов напрямую из БД
        List<User> students = courseService.getEnrolledStudents(id);

        // Статистика курса
        int studentCount = students.size();
        int lessonCount = lessons.size();
        Double averageGrade = gradeService.getAverageGradeByCourseId(id);

        model.addAttribute("course", course);
        model.addAttribute("lessons", lessons);
        model.addAttribute("isEnrolled", isEnrolled);
        model.addAttribute("isTeacher", isTeacher);
        model.addAttribute("user", user);
        model.addAttribute("students", students);
        model.addAttribute("studentCount", studentCount);
        model.addAttribute("lessonCount", lessonCount);
        model.addAttribute("averageGrade", averageGrade);

        return "course-details";
    }

    @PostMapping("/{id}/enroll")
    public String enroll(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user != null && user.getRole() == User.Role.STUDENT) {
            Optional<Course> courseOpt = courseService.findByIdWithRelations(id);
            if (courseOpt.isPresent()) {
                Course course = courseOpt.get();
                if (!courseService.isStudentEnrolled(course, user)) {
                    try {
                        courseService.enrollStudent(course, user);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        return "redirect:/courses/" + id;
    }

    @PostMapping("/{id}/unenroll")
    public String unenroll(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user != null && user.getRole() == User.Role.STUDENT) {
            Optional<Course> courseOpt = courseService.findById(id);
            if (courseOpt.isPresent()) {
                Course course = courseOpt.get();
                if (courseService.isStudentEnrolled(course, user)) {
                    try {
                        courseService.unenrollStudent(course, user);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }

        return "redirect:/courses/" + id;
    }

    @GetMapping("/create")
    public String createCourseForm(Model model) {
        return "create-course";
    }

    @PostMapping("/create")
    public String createCourse(@RequestParam String title,
                               @RequestParam String description) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user != null && user.getRole() == User.Role.TEACHER) {
            courseService.createCourse(title, description, user);
        }

        return "redirect:/courses";
    }

    @GetMapping("/{id}/edit")
    public String editCourseForm(@PathVariable Long id, Model model) {
        Optional<Course> courseOpt = courseService.findByIdWithRelations(id);
        if (courseOpt.isEmpty()) {
            return "redirect:/courses";
        }

        Course course = courseOpt.get();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null || !course.getTeacher().getId().equals(user.getId())) {
            return "redirect:/courses";
        }

        model.addAttribute("course", course);
        return "edit-course";
    }

    @PostMapping("/{id}/edit")
    public String updateCourse(@PathVariable Long id,
                               @RequestParam String title,
                               @RequestParam String description) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        Optional<Course> courseOpt = courseService.findByIdWithRelations(id);
        if (courseOpt.isPresent()) {
            Course course = courseOpt.get();
            if (user != null && course.getTeacher().getId().equals(user.getId())) {
                courseService.updateCourse(id, title, description);
            }
        }

        return "redirect:/courses/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteCourse(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        Optional<Course> courseOpt = courseService.findByIdWithRelations(id);
        if (courseOpt.isPresent()) {
            Course course = courseOpt.get();
            if (user != null && course.getTeacher().getId().equals(user.getId())) {
                courseService.deleteCourse(id);
            }
        }

        return "redirect:/courses";
    }
}
