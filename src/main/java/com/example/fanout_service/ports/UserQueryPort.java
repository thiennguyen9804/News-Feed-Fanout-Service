package com.example.fanout_service.ports;

import java.util.List;

public interface UserQueryPort {
    List<String> filterVisibleRecipients(List<String> recipientIds);
}
