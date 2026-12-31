package com.example.fanout_service.identity;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

class PostgreSqlUserSettingsReaderTest {
    private UserSettingsRepository repository;
    private PostgreSqlUserSettingsReader reader;

    @BeforeEach
    void setUp() {
        repository = mock(UserSettingsRepository.class);
        reader = new PostgreSqlUserSettingsReader(repository);
    }

    @Test
    void filtersPrivateVisibilityButKeepsPublicAndMissingSettings() {
        when(repository.findAllByUserIdIn(anyCollection())).thenReturn(List.of(
                new UserSettingsReadModel("private", "PRIVATE"),
                new UserSettingsReadModel("public", "public")
        ));

        List<String> visible = reader.filterVisibleRecipients(
                List.of("private", "public", "missing-settings"));

        assertThat(visible).containsExactly("public", "missing-settings");
    }

    @Test
    void returnsEmptyWithoutQueryingRepositoryForEmptyInput() {
        assertThat(reader.filterVisibleRecipients(List.of())).isEmpty();

        verifyNoInteractions(repository);
    }

    @Test
    void splitsLargeRecipientListsIntoBatchesOfFiveHundred() {
        when(repository.findAllByUserIdIn(anyCollection())).thenReturn(List.of());
        List<String> recipients = java.util.stream.IntStream.range(0, 501)
                .mapToObj(index -> "follower-" + index)
                .toList();

        List<String> visible = reader.filterVisibleRecipients(recipients);

        assertThat(visible).containsExactlyElementsOf(recipients);
        @SuppressWarnings("unchecked")
        org.mockito.ArgumentCaptor<Collection<String>> batchCaptor =
                (org.mockito.ArgumentCaptor<Collection<String>>) (org.mockito.ArgumentCaptor<?>)
                        org.mockito.ArgumentCaptor.forClass(Collection.class);
        verify(repository, times(2)).findAllByUserIdIn(batchCaptor.capture());
        assertThat(batchCaptor.getAllValues()).extracting(Collection::size).containsExactly(500, 1);
    }
}