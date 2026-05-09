package com.pingguomiaomiao.github_user_activity.model.events;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
// GenericEvent
public class GenericEvent extends GithubEvent {
    public GenericEvent(String type, String repoName) { super(type, repoName); }

    @Override
    public String format() {
        return String.format("Event %s on repo %s", getType(), getRepoName());
    }
}