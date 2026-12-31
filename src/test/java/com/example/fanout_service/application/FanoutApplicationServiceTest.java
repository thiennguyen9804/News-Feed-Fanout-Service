package com.example.fanout_service.application;

import com.example.fanout_service.messaging.FanoutPostToUserMessage;
import com.example.fanout_service.messaging.PostPublishedMessage;
import com.example.fanout_service.ports.SocialGraphPort;
import com.example.fanout_service.ports.UserQueryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.*;

class FanoutApplicationServiceTest {
    private SocialGraphPort socialGraphPort;
    private UserQueryPort userQueryPort;
    private FanoutTaskPublisher taskPublisher;
    private FanoutApplicationService service;

    @BeforeEach
    void setUp() {
        socialGraphPort = mock(SocialGraphPort.class);
        userQueryPort = mock(UserQueryPort.class);
        taskPublisher = mock(FanoutTaskPublisher.class);
        service = new FanoutApplicationService(socialGraphPort, userQueryPort, taskPublisher);
    }

    @Test
    void publishesTasksForVisibleFollowersReturnedByGraph() {
        OffsetDateTime createdAt = OffsetDateTime.parse("2026-12-31T10:00:00Z");
        PostPublishedMessage event = new PostPublishedMessage("event-1", "post-1", "author-1", createdAt);
        when(socialGraphPort.isCelebrity("author-1")).thenReturn(false);
        when(socialGraphPort.getEligibleFollowerIds("author-1")).thenReturn(List.of("follower-1", "follower-2"));
        when(userQueryPort.filterVisibleRecipients(List.of("follower-1", "follower-2")))
                .thenReturn(List.of("follower-2"));

        service.onPostPublished(event);

        verify(taskPublisher).publish(new FanoutPostToUserMessage("post-1", "follower-2", createdAt));
        verify(taskPublisher, times(1)).publish(any(FanoutPostToUserMessage.class));
    }

    @Test
    void skipsCelebrityPostsBeforeLookingUpFollowersOrVisibility() {
        PostPublishedMessage event = new PostPublishedMessage(
                "event-1", "post-1", "author-1", OffsetDateTime.parse("2026-12-31T10:00:00Z"));
        when(socialGraphPort.isCelebrity("author-1")).thenReturn(true);

        service.onPostPublished(event);

        verify(socialGraphPort).isCelebrity("author-1");
        verify(socialGraphPort, never()).getEligibleFollowerIds(anyString());
        verifyNoInteractions(userQueryPort, taskPublisher);
    }
}