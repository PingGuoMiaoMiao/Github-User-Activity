package com.pingguomiaomiao.github_user_activity.model.events;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public abstract class GithubEvent {
    private String type;
    private String repoName;  // 改为驼峰

    public GithubEvent(String type, String repoName) {
        this.type = type;
        this.repoName = repoName;
    }
    public abstract String format();
}