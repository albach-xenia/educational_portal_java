package com.education.portal.controller;

import com.education.portal.model.Course;
import com.education.portal.model.Lesson;
import com.education.portal.model.User;
import com.education.portal.service.CourseService;
import com.education.portal.service.LessonService;
import com.education.portal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@RequestMapping("/lessons")
public class LessonController {
    @Autowired
    private LessonService lessonService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private UserService userService;

    @GetMapping("/{id}")
    public String lessonDetails(@PathVariable Long id, Model model) {
        Optional<Lesson> lessonOpt = lessonService.findByIdWithCourse(id);
        if (lessonOpt.isEmpty()) {
            return "redirect:/courses";
        }

        Lesson lesson = lessonOpt.get();
        Course course = lesson.getCourse();
        
        if (course == null) {
            return "redirect:/courses";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null) {
            return "redirect:/login";
        }

        // Загружаем курс для получения преподавателя
        Optional<Course> courseOpt = courseService.findById(course.getId());
        if (courseOpt.isEmpty()) {
            return "redirect:/courses";
        }
        Course fullCourse = courseOpt.get();

        boolean isTeacher = fullCourse.getTeacher() != null && fullCourse.getTeacher().getId().equals(user.getId());
        
        // Прямой запрос в БД для проверки записи студента
        boolean isEnrolledStudent = user.getRole() == User.Role.STUDENT && 
                courseService.isStudentEnrolled(fullCourse, user);

        if (!isTeacher && !isEnrolledStudent) {
            return "redirect:/courses";
        }

        model.addAttribute("lesson", lesson);
        model.addAttribute("course", fullCourse);
        model.addAttribute("isTeacher", isTeacher);
        model.addAttribute("user", user);
        return "lesson-details";
    }

    @GetMapping("/create")
    public String createLessonForm(@RequestParam Long courseId, Model model) {
        Optional<Course> courseOpt = courseService.findById(courseId);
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
        return "create-lesson";
    }

    @PostMapping("/create")
    public String createLesson(@RequestParam Long courseId,
                              @RequestParam String title,
                              @RequestParam String content,
                              @RequestParam Integer orderNumber) {
        Optional<Course> courseOpt = courseService.findById(courseId);
        if (courseOpt.isPresent()) {
            lessonService.createLesson(title, content, orderNumber, courseOpt.get());
            return "redirect:/courses/" + courseId;
        }
        return "redirect:/courses";
    }

    @GetMapping("/{id}/edit")
    public String editLessonForm(@PathVariable Long id, Model model) {
        Optional<Lesson> lessonOpt = lessonService.findByIdWithCourse(id);
        if (lessonOpt.isEmpty()) {
            return "redirect:/courses";
        }

        Lesson lesson = lessonOpt.get();
        Course course = lesson.getCourse();

        if (course == null || course.getTeacher() == null) {
            return "redirect:/courses";
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user == null || !course.getTeacher().getId().equals(user.getId())) {
            return "redirect:/courses";
        }

        model.addAttribute("lesson", lesson);
        model.addAttribute("course", course);
        return "edit-lesson";
    }

    @PostMapping("/{id}/edit")
    public String updateLesson(@PathVariable Long id,
                              @RequestParam String title,
                              @RequestParam String content,
                              @RequestParam Integer orderNumber) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        Optional<Lesson> lessonOpt = lessonService.findByIdWithCourse(id);
        if (lessonOpt.isPresent()) {
            Lesson lesson = lessonOpt.get();
            Course course = lesson.getCourse();
            if (user != null && course != null && course.getTeacher().getId().equals(user.getId())) {
                lessonService.updateLesson(id, title, content, orderNumber);
                return "redirect:/courses/" + course.getId();
            }
        }

        return "redirect:/courses";
    }

    @PostMapping("/{id}/delete")
    public String deleteLesson(@PathVariable Long id) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        Optional<Lesson> lessonOpt = lessonService.findByIdWithCourse(id);
        if (lessonOpt.isPresent()) {
            Lesson lesson = lessonOpt.get();
            Course course = lesson.getCourse();
            if (user != null && course != null && course.getTeacher().getId().equals(user.getId())) {
                Long courseId = course.getId();
                lessonService.deleteLesson(id);
                return "redirect:/courses/" + courseId;
            }
        }

        return "redirect:/courses";
    }
}
