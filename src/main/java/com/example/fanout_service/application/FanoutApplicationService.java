package com.example.fanout_service.application;

import com.example.fanout_service.messaging.FanoutPostToUserMessage;
import com.example.fanout_service.messaging.PostPublishedMessage;
import com.example.fanout_service.ports.SocialGraphPort;
import com.example.fanout_service.ports.UserQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FanoutApplicationService {
    private final SocialGraphPort socialGraphPort;
    private final UserQueryPort userQueryPort;
    private final FanoutTaskPublisher taskPublisher;


    public void onPostPublished(PostPublishedMessage event) {
        if (socialGraphPort.isCelebrity(event.authorId())) {
            return;
        }

        List<String> followers = socialGraphPort.getFollowerIds(event.authorId());
        List<String> eligibleRecipients = userQueryPort.filterEligibleRecipients(followers, event.authorId());
        for (String recipientId : eligibleRecipients) {
            taskPublisher.publish(new FanoutPostToUserMessage(
                    event.postId(),
                    recipientId,
                    event.createdAt()
            ));
        }
    }
}
