package com.github.valdpq.mentoringplatform.outbox;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
public class OutboxPublisher {
    private final OutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafka;

    @Scheduled(fixedDelay = 500)
    @Transactional
    public void publish() throws Exception {
        for (OutboxEvent e : outboxRepository.findTop50ByPublishedAtIsNullOrderByIdAsc()) {
            kafka.send(e.getTopic(), e.getEventKey(), e.getPayload())
                    .get(5, TimeUnit.SECONDS);
            e.setPublishedAt(LocalDateTime.now());
        }
    }
}
