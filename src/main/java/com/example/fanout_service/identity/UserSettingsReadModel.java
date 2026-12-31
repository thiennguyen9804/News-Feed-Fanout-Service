package com.example.fanout_service.identity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Getter
@Entity
@Table(name = "user_settings")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class UserSettingsReadModel {
    @Id
    @Column(name = "user_id")
    private String userId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_settings_muted_user_ids", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "muted_user_ids")
    private Set<String> mutedUserIds = new HashSet<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_settings_blocked_user_ids", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "blocked_user_ids")
    private Set<String> blockedUserIds = new HashSet<>();

    @Column(name = "visibility")
    private String visibility = "public";

}
