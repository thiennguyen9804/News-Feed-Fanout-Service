package com.example.fanout_service.messaging;

import com.example.fanout_service.application.FanoutApplicationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PostPublishedRabbitListener {

    private final FanoutApplicationService fanoutApplicationService;


    @RabbitListener(queues = "${fanout.rabbitmq.post-published-queue}")
    public void onPostPublished(PostPublishedMessage event) {
        try {
            fanoutApplicationService.onPostPublished(event);
        } catch (RuntimeException exception) {
            log.atError()
                    .addKeyValue("event_id", event.eventId())
                    .addKeyValue("post_id", event.postId())
                    .setCause(exception)
                    .log("PostPublished fanout processing failed");
            throw exception;
        }
    }
}
