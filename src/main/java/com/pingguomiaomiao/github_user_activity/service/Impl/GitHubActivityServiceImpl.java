package com.pingguomiaomiao.github_user_activity.service.Impl;

import com.pingguomiaomiao.github_user_activity.service.GitHubActivityService;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GitHubActivityServiceImpl implements GitHubActivityService {

    private final HttpClient httpClient;

    public GitHubActivityServiceImpl() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String fetchRawEvents(String username) throws Exception {
        String url = "https://api.github.com/users/" + username + "/events";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "github-activity-cli")
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request,
                HttpResponse.BodyHandlers.ofString());

        // 检查状态码，非 200 时抛出异常（暂不细分类）
        if (response.statusCode() != 200) {
            throw new RuntimeException("GitHub API returned status: " + response.statusCode());
        }

        return response.body();
    }
}