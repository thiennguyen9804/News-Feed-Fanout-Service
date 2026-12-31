package com.example.fanout_service.graph;

import com.example.fanout_service.config.FanoutDecisionProperties;
import org.junit.jupiter.api.Test;
import org.neo4j.driver.Driver;
import org.neo4j.driver.Record;
import org.neo4j.driver.Result;
import org.neo4j.driver.Session;
import org.neo4j.driver.TransactionCallback;
import org.neo4j.driver.TransactionContext;
import org.neo4j.driver.Values;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class Neo4jSocialGraphReaderTest {
    @Test
    void graphQueryExcludesMuteAndBlockEdgesInBothDirections() {
        Driver driver = mock(Driver.class);
        Session session = mock(Session.class);
        TransactionContext transaction = mock(TransactionContext.class);
        Result result = mock(Result.class);
        Record record = mock(Record.class);
        when(driver.session()).thenReturn(session);
        when(session.executeRead(any(TransactionCallback.class))).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.execute(transaction);
        });
        when(transaction.run(anyString(), anyMap())).thenReturn(result);
        when(record.get("followerId")).thenReturn(Values.value("follower-1"));
        when(result.list(any(Function.class))).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            Function<Record, String> mapper = (Function<Record, String>) invocation.getArgument(0);
            return List.of(mapper.apply(record));
        });
        Neo4jSocialGraphReader reader = new Neo4jSocialGraphReader(driver, new FanoutDecisionProperties());

        assertThat(reader.getEligibleFollowerIds("author-1")).containsExactly("follower-1");

        org.mockito.ArgumentCaptor<String> queryCaptor = org.mockito.ArgumentCaptor.forClass(String.class);
        verify(transaction).run(queryCaptor.capture(), eq(Map.of("authorId", "author-1")));
        assertThat(queryCaptor.getValue())
                .contains("[:FOLLOWS]")
                .contains("(follower)-[:MUTES|BLOCKS]->(author)")
                .contains("(author)-[:MUTES|BLOCKS]->(follower)");
    }
}