package org.example.reading_online.utils;

import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.regex.Pattern;

@Component
@Slf4j
public class SensitiveWordFilter {
    // 线程安全的敏感词集合
    private final Set<String> sensitiveWords = new CopyOnWriteArraySet<>();
    // 敏感词正则模式缓存
    private volatile Pattern sensitivePattern;

    public boolean containsSensitiveWord(String content) {
        if (StringUtils.isBlank(content)) return false;

        String lowerContent = content.toLowerCase();
        for (String word : sensitiveWords) {
            if (lowerContent.contains(word.toLowerCase())) {
                return true; // 发现敏感词立即返回
            }
        }
        return false;
    }


    // 过滤策略枚举
    public enum FilterStrategy {
        REPLACE,    // 替换为***
        REJECT,     // 直接拒绝
        MARK        // 标记但不修改
    }

    public SensitiveWordFilter() {
        initializeWords();
        buildPattern();
    }

    /**
     * 初始化敏感词库（示例数据）
     */
    private void initializeWords() {
        sensitiveWords.addAll(Arrays.asList(
                "敏感词1", "测试敏感词", "不良信息"
        ));
    }

    /**
     * 构建正则表达式模式
     */
    private void buildPattern() {
        if (sensitiveWords.isEmpty()) {
            sensitivePattern = Pattern.compile("(?!)"); // 匹配空模式
            return;
        }

        // 转义特殊字符并按长度降序排序
        String patternStr = sensitiveWords.stream()
                .sorted((a, b) -> b.length() - a.length())
                .map(this::escapeRegex)
                .reduce((a, b) -> a + "|" + b)
                .orElse("");

        sensitivePattern = Pattern.compile(patternStr, Pattern.CASE_INSENSITIVE);
    }

    /**
     * 转义正则特殊字符
     */
    private String escapeRegex(String word) {
        return Pattern.quote(word);
    }

    /**
     * 过滤文本内容（默认替换策略）
     */
    public String filter(String content) {
        return filter(content, FilterStrategy.REPLACE);
    }

    /**
     * 带策略的过滤方法
     */
    public String filter(String content, FilterStrategy strategy) {
        if (StringUtils.isBlank(content)) return content;

        // 查找所有匹配的敏感词
        Set<String> foundWords = new LinkedHashSet<>();
        String lowerContent = content.toLowerCase();

        sensitiveWords.forEach(word -> {
            if (lowerContent.contains(word.toLowerCase())) {
                foundWords.add(word);
            }
        });

        if (!foundWords.isEmpty()) {
            log.warn("检测到敏感词 | 原始内容:{} | 匹配词:{}",
                    abbreviate(content), foundWords);

            return processContent(content, foundWords, strategy);
        }
        return content;
    }

    /**
     * 处理内容根据策略
     */
    private String processContent(String content,
                                  Set<String> words,
                                  FilterStrategy strategy) {
        return switch (strategy) {
            case REPLACE -> replaceWords(content, words);
            case REJECT -> throw new SensitiveWordException("内容包含敏感词: " + words);
            case MARK -> markWords(content, words);
        };
    }

    /**
     * 替换敏感词为***
     */
    private String replaceWords(String content, Set<String> words) {
        String result = content;
        for (String word : words) {
            result = result.replaceAll("(?i)"+escapeRegex(word), "***");
        }
        return result;
    }

    /**
     * 标记敏感词（添加标记前缀）
     */
    private String markWords(String content, Set<String> words) {
        String result = content;
        for (String word : words) {
            result = result.replaceAll("(?i)("+escapeRegex(word)+")", "[敏感词]$1");
        }
        return result;
    }

    /**
     * 内容摘要（防止日志泄露敏感信息）
     */
    private String abbreviate(String content) {
        if (content.length() <= 20) return content;
        return content.substring(0, 10) + "..." + content.substring(content.length()-7);
    }

    /**
     * 手动重新加载词库
     */
    public void reloadManually() {
        log.info("手动触发敏感词库重载");
        reloadWordLibrary();
    }

    /**
     * 定时任务自动更新
     */
    @Scheduled(fixedRate = 3600000)
    public void reloadWordLibrary() {
        try {
            // 模拟从数据库加载新词
            Set<String> newWords = loadFromDatabase();

            sensitiveWords.clear();
            sensitiveWords.addAll(newWords);
            buildPattern();

            log.info("敏感词库更新完成，当前词库数量：{}", sensitiveWords.size());
        } catch (Exception e) {
            log.error("敏感词库更新失败", e);
        }
    }

    /**
     * 模拟数据库加载（实际应替换为DAO调用）
     */
    private Set<String> loadFromDatabase() {
        return new HashSet<>(Arrays.asList(
                "新版敏感词", "测试词汇", "不良信息"
        ));
    }

    /**
     * 获取当前词库快照（只读视图）
     */
    public Set<String> getSensitiveWords() {
        return Collections.unmodifiableSet(sensitiveWords);
    }

    /**
     * 自定义异常类
     */
    public static class SensitiveWordException extends RuntimeException {
        public SensitiveWordException(String message) {
            super(message);
        }
    }
}