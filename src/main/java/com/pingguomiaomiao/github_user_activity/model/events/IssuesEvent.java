package com.pingguomiaomiao.github_user_activity.model.events;

import lombok.Getter;
import lombok.Setter;

import java.lang.invoke.StringConcatFactory;
import java.lang.invoke.SwitchPoint;

@Getter
@Setter
public class IssuesEvent extends GithubEvent {
    private String action;
    private String issueTitle;

    public IssuesEvent(String type, String repoName) { super(type, repoName); }
    public void setAction(String action) { this.action = action; }
    public void setIssueTitle(String issueTitle) { this.issueTitle = issueTitle; }

    @Override
    public String format() {
        return String.format("%s an issue titled \"%s\" in repo %s",
                action, issueTitle, getRepoName());
    }
}
