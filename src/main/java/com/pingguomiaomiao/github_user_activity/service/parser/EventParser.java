package com.pingguomiaomiao.github_user_activity.service.parser;

import com.pingguomiaomiao.github_user_activity.model.events.GenericEvent;
import com.pingguomiaomiao.github_user_activity.model.events.GithubEvent;
import com.pingguomiaomiao.github_user_activity.model.events.IssuesEvent;
import com.pingguomiaomiao.github_user_activity.model.events.PushEvent;

import java.nio.file.*;
import java.util.*;

public class EventParser {

    // 1. 拆分 JSON 数组为单个事件字符串
    public List<String> splitEventObjects(String rawJson) {
        List<String> events = new ArrayList<>();
        int depth = 0;
        boolean inString = false;
        int start = -1;

        for (int i = 0; i < rawJson.length(); i++) {
            char ch = rawJson.charAt(i);

            if (inString) {
                if (ch == '\\') {
                    i++;  // 跳过转义字符
                    continue;
                } else if (ch == '"') {
                    inString = false;
                }
                continue;
            } else {
                if (ch == '"') {
                    inString = true;
                    continue;
                }
            }

            if (ch == '{') {
                if (depth == 0) start = i;
                depth++;
            } else if (ch == '}') {
                depth--;
                if (depth == 0 && start != -1) {
                    events.add(rawJson.substring(start, i + 1));
                    start = -1;
                }
            }
        }
        return events;
    }

    // 2. 解析所有事件
    public List<GithubEvent> parseEvent(List<String> eventJsonList) {
        List<GithubEvent> result = new ArrayList<>();
        for (String eventJson : eventJsonList) {
            GithubEvent event = parseSingleEvent(eventJson);
            result.add(event);
        }
        return result;
    }

    // 3. 解析单个事件
    public GithubEvent parseSingleEvent(String eventJson) {
        String type = extractStringValue(eventJson, "type");
        String repoName = extractRepoName(eventJson);

        if (type.equals("PushEvent")) {
            String branch = extractPayloadRef(eventJson);
            int commitCount = extractPayloadCommitCount(eventJson);
            PushEvent event = new PushEvent(type, repoName);
            event.setBranch(branch);
            event.setCommitCount(commitCount);
            return event;

        } else if (type.equals("IssuesEvent")) {
            String action = extractStringValue(eventJson, "action");
            String issueTitle = extractNestedString(eventJson, "issue", "title");
            IssuesEvent event = new IssuesEvent(type, repoName);
            event.setAction(action);
            event.setIssueTitle(issueTitle);
            return event;

        } else {
            // 其他类型（PullRequestEvent, CreateEvent, WatchEvent 等）用通用事件表示
            return new GenericEvent(type, repoName);
        }
    }

    // 4. 提取嵌套对象内的字符串（如 issue.title）
    private String extractNestedString(String eventJson, String outer, String inner) {
        // 查找 "outer": {
        String outSearch = "\"" + outer + "\":";
        int outStart = eventJson.indexOf(outSearch);
        if (outStart == -1) throw new IllegalArgumentException("Outer object not found: " + outer);

        int afterOut = outStart + outSearch.length();
        while (afterOut < eventJson.length() && eventJson.charAt(afterOut) == ' ') afterOut++;
        if (afterOut >= eventJson.length() || eventJson.charAt(afterOut) != '{')
            throw new IllegalArgumentException("Outer object not starting with {");

        int objStart = afterOut;

        // 在对象内查找 "inner":
        String innerKey = "\"" + inner + "\":";
        int innerKeyStart = eventJson.indexOf(innerKey, objStart);
        if (innerKeyStart == -1) throw new IllegalArgumentException("Inner field not found: " + inner);

        int afterInner = innerKeyStart + innerKey.length();
        while (afterInner < eventJson.length() && eventJson.charAt(afterInner) == ' ') afterInner++;
        if (afterInner >= eventJson.length() || eventJson.charAt(afterInner) != '"')
            throw new IllegalArgumentException("Inner value not a string: " + inner);

        int valueStart = afterInner + 1;
        int valueEnd = eventJson.indexOf('"', valueStart);
        if (valueEnd == -1) throw new IllegalArgumentException("Malformed string for: " + inner);
        return eventJson.substring(valueStart, valueEnd);
    }

    // 5. 提取顶层字符串值，跳过空格（如 "type": "PushEvent"）
    private String extractStringValue(String json, String key) {
        String search = "\"" + key + "\":";
        int keyStart = json.indexOf(search);
        if (keyStart == -1) throw new IllegalArgumentException("Key not found: " + key);

        int afterKey = keyStart + search.length();
        while (afterKey < json.length() && json.charAt(afterKey) == ' ') afterKey++;
        if (afterKey >= json.length() || json.charAt(afterKey) != '"')
            throw new IllegalArgumentException("Value is not a string for key: " + key);

        int valueStart = afterKey + 1;
        int valueEnd = json.indexOf('"', valueStart);
        if (valueEnd == -1) throw new IllegalArgumentException("Unterminated string for key: " + key);
        return json.substring(valueStart, valueEnd);
    }

    // 6. 提取 repo.name
    private String extractRepoName(String json) {
        String repoKey = "\"repo\":";
        int repoStart = json.indexOf(repoKey);
        if (repoStart == -1) throw new IllegalArgumentException("repo not found");

        int afterRepo = repoStart + repoKey.length();
        while (afterRepo < json.length() && json.charAt(afterRepo) == ' ') afterRepo++;
        if (afterRepo >= json.length() || json.charAt(afterRepo) != '{')
            throw new IllegalArgumentException("repo object not starting with {");

        int objStart = afterRepo;

        String nameKey = "\"name\":";
        int nameKeyStart = json.indexOf(nameKey, objStart);
        if (nameKeyStart == -1) throw new IllegalArgumentException("repo.name not found");

        int afterName = nameKeyStart + nameKey.length();
        while (afterName < json.length() && json.charAt(afterName) == ' ') afterName++;
        if (afterName >= json.length() || json.charAt(afterName) != '"')
            throw new IllegalArgumentException("repo.name value not a string");

        int valueStart = afterName + 1;
        int valueEnd = json.indexOf('"', valueStart);
        if (valueEnd == -1) throw new IllegalArgumentException("Malformed repo.name");
        return json.substring(valueStart, valueEnd);
    }

    // 7. 提取 payload.ref 并简化为分支名
    private String extractPayloadRef(String json) {
        String payloadKey = "\"payload\":";
        int payloadStart = json.indexOf(payloadKey);
        if (payloadStart == -1) throw new IllegalArgumentException("payload not found");

        int afterPayload = payloadStart + payloadKey.length();
        while (afterPayload < json.length() && json.charAt(afterPayload) == ' ') afterPayload++;
        if (afterPayload >= json.length() || json.charAt(afterPayload) != '{')
            throw new IllegalArgumentException("payload object not starting with {");

        int objStart = afterPayload;

        String refKey = "\"ref\":";
        int refKeyStart = json.indexOf(refKey, objStart);
        if (refKeyStart == -1) throw new IllegalArgumentException("payload.ref not found");

        int afterRef = refKeyStart + refKey.length();
        while (afterRef < json.length() && json.charAt(afterRef) == ' ') afterRef++;
        if (afterRef >= json.length() || json.charAt(afterRef) != '"')
            throw new IllegalArgumentException("payload.ref value not a string");

        int valueStart = afterRef + 1;
        int valueEnd = json.indexOf('"', valueStart);
        if (valueEnd == -1) throw new IllegalArgumentException("Malformed payload.ref");

        String fullRef = json.substring(valueStart, valueEnd);
        return fullRef.substring(fullRef.lastIndexOf('/') + 1);
    }

    // 8. 提取 payload 提交数（安全返回）
    private int extractPayloadCommitCount(String json) {
        try {
            String payloadKey = "\"payload\":";
            int payloadStart = json.indexOf(payloadKey);
            if (payloadStart == -1) return 0;

            int afterPayload = payloadStart + payloadKey.length();
            while (afterPayload < json.length() && json.charAt(afterPayload) == ' ') afterPayload++;
            if (afterPayload >= json.length() || json.charAt(afterPayload) != '{') return 0;
            int objStart = afterPayload;

            // 注意：你的数据里没有 'size'，但这个方法不会抛异常
            String sizeKey = "\"size\":";
            int sizeKeyStart = json.indexOf(sizeKey, objStart);
            if (sizeKeyStart == -1) return 0;

            int afterSize = sizeKeyStart + sizeKey.length();
            while (afterSize < json.length() && json.charAt(afterSize) == ' ') afterSize++;
            int valueEnd = afterSize;
            while (valueEnd < json.length() && Character.isDigit(json.charAt(valueEnd))) valueEnd++;
            if (valueEnd == afterSize) return 0;
            return Integer.parseInt(json.substring(afterSize, valueEnd));
        } catch (Exception e) {
            return 0;
        }
    }

    // 9. 通用整数提取（备用）
    public int extractIntValue(String json, String key) {
        String search = "\"" + key + "\":";
        int keyStart = json.indexOf(search);
        if (keyStart == -1) throw new IllegalArgumentException("Key not found: " + key);

        int afterKey = keyStart + search.length();
        while (afterKey < json.length() && json.charAt(afterKey) == ' ') afterKey++;
        int valueEnd = afterKey;
        while (valueEnd < json.length() && Character.isDigit(json.charAt(valueEnd))) valueEnd++;
        if (valueEnd == afterKey) throw new IllegalArgumentException("Malformed int for key: " + key);
        return Integer.parseInt(json.substring(afterKey, valueEnd));
    }

    // 10. 测试入口
    public static void main(String[] args) throws Exception {
        String rawJson = new String(Files.readAllBytes(Path.of("/home/chen/IdeaProjects/GitHub_User_Activity/user_activity.json")));
        EventParser parser = new EventParser();
        List<String> eventStrings = parser.splitEventObjects(rawJson);
        List<GithubEvent> events = parser.parseEvent(eventStrings);
        for (GithubEvent event : events) {
            System.out.println(event.format());
        }
    }
}