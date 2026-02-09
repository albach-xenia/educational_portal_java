package com.education.portal.service;

import com.education.portal.model.Lesson;
import com.education.portal.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class LessonService {
    @Autowired
    private LessonRepository lessonRepository;

    public Lesson createLesson(String title, String content, Integer orderNumber, com.education.portal.model.Course course) {
        Lesson lesson = new Lesson();
        lesson.setTitle(title);
        lesson.setContent(content);
        lesson.setOrderNumber(orderNumber);
        lesson.setCourse(course);
        return lessonRepository.save(lesson);
    }

    public List<Lesson> getLessonsByCourseId(Long courseId) {
        return lessonRepository.findByCourseIdOrderByOrderNumber(courseId);
    }

    public Optional<Lesson> findById(Long id) {
        return lessonRepository.findById(id);
    }

    public Optional<Lesson> findByIdWithCourse(Long id) {
        return lessonRepository.findByIdWithCourse(id);
    }

    public Lesson updateLesson(Long id, String title, String content, Integer orderNumber) {
        Optional<Lesson> lessonOpt = findById(id);
        if (lessonOpt.isPresent()) {
            Lesson lesson = lessonOpt.get();
            lesson.setTitle(title);
            lesson.setContent(content);
            lesson.setOrderNumber(orderNumber);
            return lessonRepository.save(lesson);
        }
        return null;
    }

    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }
}
