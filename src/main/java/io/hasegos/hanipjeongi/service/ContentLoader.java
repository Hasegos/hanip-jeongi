package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.util.SubjectSlugs;
import io.hasegos.hanipjeongi.dto.ContentPlan;
import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.dto.ContentQuiz;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * 앱을 시작할 때 {@code content/} 의 이론 · 문제 · 계획 JSON 을 읽고 검증한다. 하나라도 어긋나면 시작하지 않는다.
 */
@Slf4j
@Component
public class ContentLoader {

    private static final Pattern KEY = Pattern.compile("(" + SubjectSlugs.PATTERN + ")/[a-z0-9-]+");

    private final Map<String, ContentTopic> topics = new TreeMap<>();
    private final Map<String, ContentQuiz> quizzes = new TreeMap<>();
    private final Map<String, ContentQuestion> questions = new HashMap<>();
    private final Map<String, ContentPlan> plans = new HashMap<>();
    private final List<String> errors = new ArrayList<>();

    /**
     * 이론 · 문제 파일을 읽어 {@code 과목/개념} 으로 색인한다.
     *
     * @param resolver 리소스 탐색기
     * @throws IllegalStateException 읽기 실패 또는 검증 실패. 메시지에 문제 목록이 들어간다
     */
    public ContentLoader(ResourcePatternResolver resolver) {
        JsonMapper mapper = JsonMapper.builder()
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .build();

        Map<String, ContentTopic> loadedTopics = read(resolver, mapper, "topics", ContentTopic.class);
        Map<String, ContentQuiz> loadedQuizzes = read(resolver, mapper, "quiz", ContentQuiz.class);
        loadedTopics.forEach((key, topic) -> {
            validateTopic(key, topic);
            String fragment = "fragments/" + topic.concept();
            boolean templatesExist = Stream.of("topics/" + key, fragment + "-figure", fragment + "-steps")
                    .allMatch(name -> resolver.getResource("classpath:templates/" + name + ".html").exists());
            if (!loadedQuizzes.containsKey(key) || !templatesExist) {
                errors.add("topics/" + key + ": 문제 파일, 이론 템플릿, 그림 · 단계 조각이 있어야 합니다");
            }
        });
        validateQuizzes(loadedQuizzes, loadedTopics);
        readPlans(resolver, mapper, loadedTopics);
        if (!errors.isEmpty()) {
            throw new IllegalStateException("콘텐츠 검증에 실패했습니다\n" + String.join("\n", errors));
        }

        topics.putAll(loadedTopics);
        quizzes.putAll(loadedQuizzes);
        quizzes.values().forEach(quiz -> quiz.questions()
                .forEach(question -> questions.put(question.id(), question)));
        log.info("콘텐츠 검증 완료 - 개념 {}, 문제 {}", topics.size(), questions.size());
    }

    /**
     * 개념의 이론 페이지를 찾는다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 이론 페이지. 없으면 빈 값
     */
    public Optional<ContentTopic> topic(String subject, String concept) {
        return Optional.ofNullable(topics.get(subject + "/" + concept));
    }

    /**
     * 이론 페이지를 과목 · 개념 순으로 돌려준다.
     *
     * @return 이론 페이지 목록
     */
    public List<ContentTopic> topics() {
        return List.copyOf(topics.values());
    }

    /**
     * 개념의 문제 묶음을 찾는다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 문제 묶음. 없으면 빈 값
     */
    public Optional<ContentQuiz> quiz(String subject, String concept) {
        return Optional.ofNullable(quizzes.get(subject + "/" + concept));
    }

    /**
     * 문제 묶음을 과목 · 개념 순으로 돌려준다.
     *
     * @return 문제 묶음 목록
     */
    public List<ContentQuiz> quizzes() {
        return List.copyOf(quizzes.values());
    }

    /**
     * id 로 문제를 찾는다.
     *
     * @param id 문제 id
     * @return 문제. 없으면 빈 값
     */
    public Optional<ContentQuestion> question(String id) {
        return Optional.ofNullable(questions.get(id));
    }

    /**
     * 8주 계획을 돌려준다.
     *
     * @param cert 자격증 키
     * @return 계획
     * @throws IllegalStateException 그 자격증의 계획 파일이 없을 때
     */
    public ContentPlan plan(String cert) {
        ContentPlan plan = plans.get(cert);
        if (plan == null) {
            throw new IllegalStateException("계획 파일이 없습니다: " + cert);
        }
        return plan;
    }

    /**
     * 8주 계획을 읽고 Day 순번, 과목, 이론 연결을 검사한다.
     *
     * @param resolver     리소스 탐색기
     * @param mapper       JSON 매퍼
     * @param loadedTopics 읽은 이론 페이지
     */
    private void readPlans(ResourcePatternResolver resolver, JsonMapper mapper,
                           Map<String, ContentTopic> loadedTopics) {
        try {
            for (Resource resource : resolver.getResources("classpath*:content/plan/*.json")) {
                try (InputStream input = resource.getInputStream()) {
                    ContentPlan plan = mapper.readValue(input, ContentPlan.class);
                    plans.put(plan.cert(), plan);
                    for (int i = 0; i < plan.days().size(); i++) {
                        ContentPlan.Day day = plan.days().get(i);
                        boolean subjectOk = day.subject().equals("review")
                                || day.subject().matches(SubjectSlugs.PATTERN);
                        boolean conceptsOk = day.concepts().stream()
                                .allMatch(concept -> loadedTopics.containsKey(day.subject() + "/" + concept));
                        if (day.n() != i + 1 || !subjectOk || !conceptsOk) {
                            errors.add("plan/" + plan.cert() + ": Day " + day.n() + " 의 순번, 과목, 개념이 틀립니다");
                        }
                    }
                } catch (RuntimeException e) {
                    errors.add("plan/" + resource.getFilename() + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            errors.add("계획 폴더를 읽지 못했습니다 (" + e.getMessage() + ")");
        }
    }

    /**
     * 폴더 아래의 JSON 을 모두 읽는다. 읽지 못한 파일은 오류 목록에 쌓는다.
     *
     * @param <T>      읽을 값의 타입
     * @param resolver 리소스 탐색기
     * @param mapper   JSON 매퍼
     * @param folder   {@code content/} 아래 폴더
     * @param type     변환할 타입
     * @return 파일 위치의 {@code 과목/개념} 으로 색인한 값
     */
    private <T> Map<String, T> read(ResourcePatternResolver resolver, JsonMapper mapper, String folder,
                                    Class<T> type) {
        Map<String, T> result = new LinkedHashMap<>();
        try {
            for (Resource resource : resolver.getResources("classpath*:content/" + folder + "/*/*.json")) {
                String url = resource.getURL().toString();
                String[] parts = url.substring(0, url.length() - ".json".length()).split("/");
                String key = parts[parts.length - 2] + "/" + parts[parts.length - 1];
                try (InputStream input = resource.getInputStream()) {
                    result.put(key, mapper.readValue(input, type));
                } catch (RuntimeException e) {
                    errors.add(folder + "/" + key + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            errors.add("콘텐츠 폴더를 읽지 못했습니다: " + folder + " (" + e.getMessage() + ")");
        }
        return result;
    }

    /**
     * 이론 페이지의 필수 값, 파일 위치, 주소 형식을 검사한다.
     *
     * @param key   파일 위치의 {@code 과목/개념}
     * @param topic 읽은 값
     */
    private void validateTopic(String key, ContentTopic topic) {
        if (!key.equals(topic.subject() + "/" + topic.concept())) {
            errors.add("topics/" + key + ": subject · concept 이 파일 위치와 다릅니다");
        }
        if (!KEY.matcher(key).matches()) {
            errors.add("topics/" + key + ": 과목 · 개념 주소 형식이 틀립니다");
        }
        if (topic.chapter() == null || topic.title() == null || topic.lead() == null || topic.summary() == null
                || topic.metaDescription() == null || topic.updatedOn() == null) {
            errors.add("topics/" + key + ": chapter, title, lead, summary, metaDescription, updatedOn 은 필수입니다");
        }
    }

    /**
     * 문제 묶음이 이론 페이지와 짝이 맞는지, 문제 id 가 겹치지 않는지 검사한다.
     *
     * @param loadedQuizzes 읽은 문제 묶음
     * @param loadedTopics  읽은 이론 페이지
     */
    private void validateQuizzes(Map<String, ContentQuiz> loadedQuizzes, Map<String, ContentTopic> loadedTopics) {
        Map<String, String> owners = new HashMap<>();
        loadedQuizzes.forEach((key, quiz) -> {
            if (!key.equals(quiz.subject() + "/" + quiz.concept()) || !loadedTopics.containsKey(key)) {
                errors.add("quiz/" + key + ": 파일 위치가 다르거나 이론 페이지가 없습니다");
            }
            quiz.questions().forEach(question -> {
                if (owners.put(question.id(), key) != null) {
                    errors.add("quiz/" + key + ": 문제 id 가 겹칩니다: " + question.id());
                }
            });
        });
    }
}