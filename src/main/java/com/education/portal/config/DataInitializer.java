package com.education.portal.config;

import com.education.portal.model.Course;
import com.education.portal.model.Grade;
import com.education.portal.model.User;
import com.education.portal.repository.CourseRepository;
import com.education.portal.repository.GradeRepository;
import com.education.portal.repository.UserRepository;
import com.education.portal.service.CourseService;
import com.education.portal.service.GradeService;
import com.education.portal.service.LessonService;
import com.education.portal.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements CommandLineRunner {
    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private LessonService lessonService;

    @Autowired
    private GradeService gradeService;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GradeRepository gradeRepository;

    @Override
    @Transactional
    public void run(String... args) {
        User teacher = userService.findByUsername("teacher").orElse(null);
        if (teacher == null) {
            teacher = userService.createUser("teacher", "teacher", "teacher@example.com", User.Role.TEACHER);
        }

        User student = userService.findByUsername("student").orElse(null);
        if (student == null) {
            student = userService.createUser("student", "student", "student@example.com", User.Role.STUDENT);
        }

        User student2 = userService.findByUsername("student2").orElse(null);
        if (student2 == null) {
            student2 = userService.createUser("student2", "student2", "student2@example.com", User.Role.STUDENT);
        }

        User student3 = userService.findByUsername("student3").orElse(null);
        if (student3 == null) {
            student3 = userService.createUser("student3", "student3", "student3@example.com", User.Role.STUDENT);
        }

        User teacher2 = userService.findByUsername("teacher2").orElse(null);
        if (teacher2 == null) {
            teacher2 = userService.createUser("teacher2", "teacher2", "teacher2@example.com", User.Role.TEACHER);
        }

        if (courseService.getAllCourses().isEmpty()) {
            Course javaCourse = courseService.createCourse(
                "Основы Java",
                "Введение в программирование на Java. Изучение базовых концепций, синтаксиса и объектно-ориентированного программирования.",
                teacher
            );

            lessonService.createLesson(
                "Введение в Java",
                "Java - это объектно-ориентированный язык программирования высокого уровня. В этом уроке мы изучим историю языка, его основные особенности и установим необходимое программное обеспечение.",
                1,
                javaCourse
            );

            lessonService.createLesson(
                "Переменные и типы данных",
                "В Java все переменные должны быть объявлены с указанием типа. Основные типы данных: int, double, boolean, String и другие. Рассмотрим правила именования переменных и их область видимости.",
                2,
                javaCourse
            );

            lessonService.createLesson(
                "Управляющие конструкции",
                "Изучим условные операторы (if-else, switch) и циклы (for, while, do-while). Эти конструкции позволяют управлять потоком выполнения программы.",
                3,
                javaCourse
            );

            Course springCourse = courseService.createCourse(
                "Spring Framework",
                "Изучение Spring Framework для создания enterprise-приложений. Dependency Injection, Spring Boot, работа с базами данных.",
                teacher
            );

            lessonService.createLesson(
                "Введение в Spring",
                "Spring Framework - это популярный фреймворк для разработки Java-приложений. Основные концепции: IoC (Inversion of Control) и Dependency Injection. Рассмотрим архитектуру Spring и его преимущества.",
                1,
                springCourse
            );

            lessonService.createLesson(
                "Spring Boot",
                "Spring Boot упрощает разработку приложений на Spring. Автоконфигурация, встроенный сервер, starter-зависимости. Создадим первое Spring Boot приложение.",
                2,
                springCourse
            );

            lessonService.createLesson(
                "Spring Data JPA",
                "Работа с базами данных через Spring Data JPA. Репозитории, сущности, связи между таблицами. Изучим основные аннотации и методы работы с данными.",
                3,
                springCourse
            );

            Course webCourse = courseService.createCourse(
                "Веб-разработка на Java",
                "Создание веб-приложений с использованием Java технологий. Servlets, JSP, Spring MVC, REST API.",
                teacher
            );

            lessonService.createLesson(
                "Основы веб-разработки",
                "HTTP протокол, клиент-серверная архитектура, MVC паттерн. Понимание основ необходимо для создания современных веб-приложений.",
                1,
                webCourse
            );

            lessonService.createLesson(
                "Spring MVC",
                "Spring MVC - фреймворк для создания веб-приложений. Контроллеры, представления, обработка запросов. Создание RESTful API.",
                2,
                webCourse
            );

            lessonService.createLesson(
                "REST API и JSON",
                "Создание RESTful веб-сервисов. Работа с JSON, обработка HTTP запросов, создание API endpoints.",
                3,
                webCourse
            );

            // Дополнительные курсы
            Course databaseCourse = courseService.createCourse(
                "Базы данных и SQL",
                "Изучение реляционных баз данных, SQL запросов, проектирования схем БД. PostgreSQL, MySQL, оптимизация запросов.",
                teacher2
            );

            lessonService.createLesson(
                "Введение в базы данных",
                "Основные концепции реляционных баз данных. Таблицы, связи, нормализация. Типы данных SQL.",
                1,
                databaseCourse
            );

            lessonService.createLesson(
                "SQL запросы",
                "SELECT, INSERT, UPDATE, DELETE. JOIN операции, подзапросы, агрегатные функции. Оптимизация производительности.",
                2,
                databaseCourse
            );

            lessonService.createLesson(
                "Проектирование БД",
                "ER-диаграммы, нормализация форм, индексы, транзакции. Лучшие практики проектирования баз данных.",
                3,
                databaseCourse
            );

            Course algorithmsCourse = courseService.createCourse(
                "Алгоритмы и структуры данных",
                "Изучение основных алгоритмов и структур данных. Сложность алгоритмов, сортировки, поиск, графы, деревья.",
                teacher
            );

            lessonService.createLesson(
                "Введение в алгоритмы",
                "Понятие алгоритма, временная и пространственная сложность. Big O нотация. Анализ эффективности алгоритмов.",
                1,
                algorithmsCourse
            );

            lessonService.createLesson(
                "Структуры данных",
                "Массивы, списки, стеки, очереди, хеш-таблицы. Реализация и применение различных структур данных.",
                2,
                algorithmsCourse
            );

            lessonService.createLesson(
                "Алгоритмы сортировки",
                "Пузырьковая сортировка, быстрая сортировка, сортировка слиянием. Сравнение эффективности алгоритмов.",
                3,
                algorithmsCourse
            );

            lessonService.createLesson(
                "Деревья и графы",
                "Бинарные деревья, обход деревьев, красно-черные деревья. Представление графов, алгоритмы поиска в графах.",
                4,
                algorithmsCourse
            );

            // Записываем студентов на курсы
            javaCourse.getStudents().add(student);
            javaCourse.getStudents().add(student2);
            springCourse.getStudents().add(student);
            springCourse.getStudents().add(student2);
            springCourse.getStudents().add(student3);
            webCourse.getStudents().add(student);
            webCourse.getStudents().add(student3);
            databaseCourse.getStudents().add(student2);
            databaseCourse.getStudents().add(student3);
            algorithmsCourse.getStudents().add(student);
            algorithmsCourse.getStudents().add(student2);
            algorithmsCourse.getStudents().add(student3);
            
            javaCourse = courseRepository.save(javaCourse);
            springCourse = courseRepository.save(springCourse);
            webCourse = courseRepository.save(webCourse);
            databaseCourse = courseRepository.save(databaseCourse);
            algorithmsCourse = courseRepository.save(algorithmsCourse);

            // Создаём оценки для студента 1
            Grade grade1 = new Grade();
            grade1.setCourse(javaCourse);
            grade1.setStudent(student);
            grade1.setScore(85);
            grade1.setComment("Хорошая работа, но есть что улучшить");
            grade1.setAssignmentName("Домашнее задание 1");
            gradeRepository.save(grade1);

            Grade grade2 = new Grade();
            grade2.setCourse(javaCourse);
            grade2.setStudent(student);
            grade2.setScore(92);
            grade2.setComment("Отлично выполнено");
            grade2.setAssignmentName("Контрольная работа");
            gradeRepository.save(grade2);

            Grade grade3 = new Grade();
            grade3.setCourse(springCourse);
            grade3.setStudent(student);
            grade3.setScore(88);
            grade3.setComment("Хорошее понимание материала");
            grade3.setAssignmentName("Проект Spring Boot");
            gradeRepository.save(grade3);

            Grade grade4 = new Grade();
            grade4.setCourse(springCourse);
            grade4.setStudent(student);
            grade4.setScore(95);
            grade4.setComment("Превосходно!");
            grade4.setAssignmentName("Финальный экзамен");
            gradeRepository.save(grade4);

            Grade grade5 = new Grade();
            grade5.setCourse(webCourse);
            grade5.setStudent(student);
            grade5.setScore(90);
            grade5.setComment("Отличная работа с REST API");
            grade5.setAssignmentName("Проект REST API");
            gradeRepository.save(grade5);

            Grade grade6 = new Grade();
            grade6.setCourse(algorithmsCourse);
            grade6.setStudent(student);
            grade6.setScore(87);
            grade6.setComment("Хорошее понимание алгоритмов");
            grade6.setAssignmentName("Лабораторная работа 1");
            gradeRepository.save(grade6);

            // Оценки для студента 2
            Grade grade7 = new Grade();
            grade7.setCourse(javaCourse);
            grade7.setStudent(student2);
            grade7.setScore(78);
            grade7.setComment("Нужно больше практики");
            grade7.setAssignmentName("Домашнее задание 1");
            gradeRepository.save(grade7);

            Grade grade8 = new Grade();
            grade8.setCourse(springCourse);
            grade8.setStudent(student2);
            grade8.setScore(82);
            grade8.setComment("Удовлетворительно");
            grade8.setAssignmentName("Проект Spring Boot");
            gradeRepository.save(grade8);

            Grade grade9 = new Grade();
            grade9.setCourse(databaseCourse);
            grade9.setStudent(student2);
            grade9.setScore(91);
            grade9.setComment("Отличное знание SQL");
            grade9.setAssignmentName("Контрольная работа");
            gradeRepository.save(grade9);

            Grade grade10 = new Grade();
            grade10.setCourse(algorithmsCourse);
            grade10.setStudent(student2);
            grade10.setScore(89);
            grade10.setComment("Хорошая работа");
            grade10.setAssignmentName("Лабораторная работа 1");
            gradeRepository.save(grade10);

            // Оценки для студента 3
            Grade grade11 = new Grade();
            grade11.setCourse(springCourse);
            grade11.setStudent(student3);
            grade11.setScore(96);
            grade11.setComment("Превосходное выполнение!");
            grade11.setAssignmentName("Проект Spring Boot");
            gradeRepository.save(grade11);

            Grade grade12 = new Grade();
            grade12.setCourse(webCourse);
            grade12.setStudent(student3);
            grade12.setScore(94);
            grade12.setComment("Отличная работа");
            grade12.setAssignmentName("Проект REST API");
            gradeRepository.save(grade12);

            Grade grade13 = new Grade();
            grade13.setCourse(databaseCourse);
            grade13.setStudent(student3);
            grade13.setScore(88);
            grade13.setComment("Хорошее понимание");
            grade13.setAssignmentName("Контрольная работа");
            gradeRepository.save(grade13);
        }
    }
}
