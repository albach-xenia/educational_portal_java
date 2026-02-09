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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/profile")
public class ProfileController {
    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private GradeService gradeService;

    @GetMapping
    public String profile(Model model) {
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

        List<Grade> grades = List.of();
        if (user.getRole() == User.Role.STUDENT) {
            grades = gradeService.getGradesByStudentId(user.getId());
        }
        model.addAttribute("grades", grades);

        model.addAttribute("user", user);
        model.addAttribute("courses", courses);
        return "profile";
    }

    @PostMapping("/update-email")
    public String updateEmail(@RequestParam String email) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user != null) {
            if (userService.findByEmail(email).isEmpty() || user.getEmail().equals(email)) {
                user.setEmail(email);
                userService.updateUser(user);
            }
        }

        return "redirect:/profile";
    }

    @PostMapping("/update-password")
    public String updatePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user != null) {
            if (userService.validatePassword(user, currentPassword)) {
                userService.updatePassword(user, newPassword);
                return "redirect:/profile?passwordUpdated=true";
            } else {
                List<Course> courses;
                if (user.getRole() == User.Role.TEACHER) {
                    courses = courseService.getCoursesByTeacher(user);
                } else {
                    courses = courseService.getCoursesByStudent(user);
                }
                model.addAttribute("user", user);
                model.addAttribute("courses", courses);
                model.addAttribute("passwordError", "Неверный текущий пароль");
                return "profile";
            }
        }

        return "redirect:/profile";
    }
}
