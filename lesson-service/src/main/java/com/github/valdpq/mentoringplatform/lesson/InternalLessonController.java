package com.github.valdpq.mentoringplatform.lesson;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/lessons")
@RequiredArgsConstructor
public class InternalLessonController {

    private final LessonService lessonService;

    public record LessonInfo(Long id, Long mentorId, Long studentId, String studentName, String status) {}

    @GetMapping("/{id}")
    public LessonInfo get(@PathVariable Long id) {
        Lesson l = lessonService.find(id);
        return new LessonInfo(l.getId(), l.getMentorId(), l.getStudentId(),
                l.getStudentName(), l.getStatus().name());
    }
}
