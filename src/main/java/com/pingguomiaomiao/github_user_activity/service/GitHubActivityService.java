package com.pingguomiaomiao.github_user_activity.service;

public interface GitHubActivityService {
    String fetchRawEvents(String username) throws Exception;
}
