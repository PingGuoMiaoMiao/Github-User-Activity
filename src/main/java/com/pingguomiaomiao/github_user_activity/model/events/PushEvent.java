package com.pingguomiaomiao.github_user_activity.model.events;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PushEvent extends GithubEvent {
    private String branch;      // 分支名，如 main
    private int commitCount;    // 提交数

    public PushEvent(String type, String repoName) {
        super(type, repoName);
    }

    public void setBranch(String branch) { this.branch = branch; }
    public void setCommitCount(int commitCount) { this.commitCount = commitCount; }

    @Override
    public String format() {
        // 根据 commitCount 是否大于0 调整输出
        if (commitCount > 0) {
            return String.format("Pushed %d commit(s) to %s in repo %s",
                    commitCount, branch, getRepoName());
        } else {
            return String.format("Pushed to %s in repo %s", branch, getRepoName());
        }
    }
}