package com.pingguomiaomiao.github_user_activity.cli;

import com.pingguomiaomiao.github_user_activity.model.events.GithubEvent;
import com.pingguomiaomiao.github_user_activity.service.Impl.GitHubActivityServiceImpl;
import com.pingguomiaomiao.github_user_activity.service.parser.EventParser;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.util.List;

@Command(name = "github-activity",
        mixinStandardHelpOptions = true,
        description = "GitHub User Activity - Check my recent GitHub activity")
public class GitHubUserActivityCLI implements Runnable {

    private GitHubActivityServiceImpl gitHubActivityService = new GitHubActivityServiceImpl();
    @Parameters(index = "0", description = "GitHub username")
    private String username;

    @Override
    public void run() {
        System.out.println("Fetching activity for user: " + username);

        try {
            // 1. 从网络获取原始 JSON
            String rawJson = gitHubActivityService.fetchRawEvents(username);

            // 2. 切割并解析
            EventParser parser = new EventParser();
            List<String> eventStrings = parser.splitEventObjects(rawJson);
            List<GithubEvent> events = parser.parseEvent(eventStrings);

            // 3. 打印格式化输出
            for (GithubEvent event : events) {
                System.out.println("- " + event.format());
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new GitHubUserActivityCLI()).execute(args);
        System.exit(exitCode);
    }
}