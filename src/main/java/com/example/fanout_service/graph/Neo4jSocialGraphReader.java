package com.example.fanout_service.graph;

import com.example.fanout_service.config.FanoutDecisionProperties;
import com.example.fanout_service.ports.SocialGraphPort;
import lombok.RequiredArgsConstructor;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Session;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class Neo4jSocialGraphReader implements SocialGraphPort {
    private final Driver driver;
    private final FanoutDecisionProperties properties;

    @Override
    public boolean isCelebrity(String authorId) {
        long count;
        try (Session session = driver.session()) {
            count = session.executeRead(transaction -> transaction.run(
                    """
                            MATCH (:User {id: $authorId})<-[:FOLLOWS]-(:User)
                            RETURN count(*) AS followerCount
                            """,
                    Map.of("authorId", authorId)
            ).single().get("followerCount").asLong());
        }
        return count >= properties.getCelebrityThreshold();
    }

    @Override
    public List<String> getEligibleFollowerIds(String authorId) {
        try (Session session = driver.session()) {
            return session.executeRead(transaction -> transaction.run(
                    """
                            MATCH (follower:User)-[:FOLLOWS]->(author:User {id: $authorId})
                            WHERE NOT EXISTS {
                                MATCH (follower)-[:MUTES|BLOCKS]->(author)
                            }
                            AND NOT EXISTS {
                                MATCH (author)-[:MUTES|BLOCKS]->(follower)
                            }
                            RETURN follower.id AS followerId
                            """,
                    Map.of("authorId", authorId)
            ).list(record -> record.get("followerId").asString()));
        }
    }
}
