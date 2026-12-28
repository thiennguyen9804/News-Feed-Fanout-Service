package com.example.fanout_service.messaging;

import com.example.fanout_service.application.FanoutTaskPublisher;
import com.example.fanout_service.config.FanoutRabbitProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
@RequiredArgsConstructor
public class RabbitFanoutTaskPublisher implements FanoutTaskPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final FanoutRabbitProperties properties;

    @Override
    public void publish(FanoutPostToUserMessage message) {
        CorrelationData correlationData = new CorrelationData(UUID.randomUUID().toString());
        rabbitTemplate.convertAndSend("", properties.getDeliveryQueue(), message, correlationData);

        try {
            CorrelationData.Confirm confirm = correlationData.getFuture()
                    .get(properties.getConfirmTimeout().toMillis(), TimeUnit.MILLISECONDS);
            if (!confirm.ack()) {
                throw new AmqpException("RabbitMQ rejected fanout delivery task");
            }
            if (correlationData.getReturned() != null) {
                throw new AmqpException("RabbitMQ returned fanout delivery task as unroutable");
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new AmqpException("Interrupted while waiting for RabbitMQ publisher confirm", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new AmqpException("RabbitMQ publisher confirm failed", exception);
        }
    }
}
