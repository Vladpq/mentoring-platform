package com.github.valdpq.mentoringplatform.lesson;

import com.github.valdpq.mentoringplatform.common.security.TokenUser;
import com.github.valdpq.mentoringplatform.lesson.dto.CreateLessonRequest;
import com.github.valdpq.mentoringplatform.lesson.dto.LessonResponse;
import com.github.valdpq.mentoringplatform.lesson.dto.UpdateLessonStatusRequest;
import com.github.valdpq.mentoringplatform.lesson.event.LessonCompletedEvent;
import com.github.valdpq.mentoringplatform.lesson.event.LessonEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final LessonEventProducer lessonEventProducer;
    private final UserClient userClient;

    public LessonResponse bookLesson(CreateLessonRequest request) {
        UserClient.ProfileDto mentor = userClient.mentor(request.mentorId());
        UserClient.ProfileDto student = userClient.student(TokenUser.current().profileId());

        Lesson lesson = Lesson.builder()
                .mentorId(mentor.id()).mentorName(mentor.fullName())
                .studentId(student.id()).studentName(student.fullName())
                .topic(request.topic())
                .startTime(request.startTime())
                .durationMinutes(request.durationMinutes())
                .build();

        synchronized (this) {
            if (lessonRepository.existsByMentorIdAndStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                    mentor.id(), LessonStatus.SCHEDULED,
                    request.startTime().plusMinutes(request.durationMinutes()), request.startTime())) {
                throw new LessonOverlapException("Lesson time conflicts with an existing booking");
            }
            lessonRepository.saveAndFlush(lesson);
        }
        return LessonResponse.fromEntity(lesson);
    }

    public Page<LessonResponse> getMyLessons(Pageable pageable) {
        TokenUser user = TokenUser.current();
        Page<Lesson> lessons = user.role().equals("ROLE_MENTOR")
                ? lessonRepository.findAllByMentorId(user.profileId(), pageable)
                : lessonRepository.findAllByStudentId(user.profileId(), pageable);
        return lessons.map(LessonResponse::fromEntity);
    }

    @Transactional
    public LessonResponse changeLessonStatus(Long lessonId, UpdateLessonStatusRequest request) {
        Lesson lesson = find(lessonId);
        if (!lesson.getMentorId().equals(TokenUser.current().profileId())) {
            throw new InvalidSessionOwnerException("Cannot change status of someone else's lesson");
        }
        if (lesson.getStatus() != LessonStatus.SCHEDULED) {
            throw new IllegalLessonStatusTransitionException(
                    "Cannot change status of a " + lesson.getStatus() + " lesson");
        }
        lesson.setStatus(request.newStatus());
        if (lesson.getStatus() == LessonStatus.COMPLETED) {
            lessonEventProducer.publishLessonCompleted(new LessonCompletedEvent(
                    lesson.getId(), lesson.getMentorId(), lesson.getStudentId()));
        }
        return LessonResponse.fromEntity(lesson);
    }

    public Lesson find(Long id) {
        return lessonRepository.findById(id)
                .orElseThrow(() -> new LessonNotFoundException("Lesson not found"));
    }
}
