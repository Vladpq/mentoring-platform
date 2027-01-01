package com.github.valdpq.mentoringplatform.lesson.event;

import com.github.valdpq.mentoringplatform.outbox.OutboxEvent;
import com.github.valdpq.mentoringplatform.outbox.OutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

@Service
@RequiredArgsConstructor
public class LessonEventProducer {
    private final OutboxRepository outbox;
    private final JsonMapper jsonMapper;

    public void publishLessonCompleted(LessonCompletedEvent event) {
        outbox.save(new OutboxEvent("lesson-completed",
                event.lessonId().toString(), jsonMapper.writeValueAsString(event)));
    }
}
