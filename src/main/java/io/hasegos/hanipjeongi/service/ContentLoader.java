package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.common.util.SiteNav;
import io.hasegos.hanipjeongi.common.util.SubjectSlugs;
import io.hasegos.hanipjeongi.dto.ContentMock;
import io.hasegos.hanipjeongi.dto.ContentPlan;
import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.dto.ContentQuiz;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Pattern;

/**
 * 시작할 때 {@code content/} 의 이론 · 문제 · 계획 JSON 을 읽고 검증한다.
 */
@Slf4j
@Component
public class ContentLoader {

    private static final Pattern KEY = Pattern.compile("(" + SubjectSlugs.PATTERN + ")/[a-z0-9-]+");

    private final Map<String, ContentTopic> topics = new TreeMap<>();
    private final Map<String, ContentQuiz> quizzes = new TreeMap<>();
    private final Map<Integer, ContentMock> mocks = new TreeMap<>();
    private final Map<String, ContentQuestion> questions = new HashMap<>();
    private final Map<String, ContentPlan> plans = new HashMap<>();
    private final Map<String, String> texts = new TreeMap<>();
    private final Set<String> figures = new TreeSet<>();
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
            String fragment = "figures/" + key;
            boolean bodyExists = exists(resolver, "topics/" + key);
            boolean figureExists = exists(resolver, fragment + "-figure");
            boolean stepsExists = exists(resolver, fragment + "-steps");
            if (!loadedQuizzes.containsKey(key) || !bodyExists) {
                errors.add("topics/" + key + ": 문제 파일과 이론 템플릿이 있어야 합니다");
            }
            if (figureExists != stepsExists) {
                errors.add("topics/" + key + ": 그림 조각과 단계 조각은 둘 다 있거나 둘 다 없어야 합니다");
            } else if (figureExists) {
                figures.add(key);
            }
            if (bodyExists) {
                texts.put(topic.path(), text(resolver, "topics/" + key)
                        + (stepsExists ? text(resolver, fragment + "-steps") : ""));
            }
        });
        validateQuizzes(loadedQuizzes, loadedTopics);
        Map<Integer, ContentMock> loadedMocks = readMocks(resolver, mapper, loadedTopics, loadedQuizzes);
        readPlans(resolver, mapper, loadedTopics, loadedMocks);
        if (!errors.isEmpty()) {
            throw new IllegalStateException("콘텐츠 검증에 실패했습니다\n" + String.join("\n", errors));
        }

        topics.putAll(loadedTopics);
        quizzes.putAll(loadedQuizzes);
        mocks.putAll(loadedMocks);
        quizzes.values().forEach(quiz -> quiz.questions()
                .forEach(question -> questions.put(question.id(), question)));
        log.info("콘텐츠 검증 완료 - 개념 {}, 문제 {}, 모의고사 {}회", topics.size(), questions.size(), mocks.size());
    }

    /**
     * 템플릿 파일이 있는지 본다.
     *
     * @param resolver 리소스 탐색기
     * @param name     {@code templates/} 아래의 이름 (확장자 없이)
     * @return 있으면 true
     */
    private static boolean exists(ResourcePatternResolver resolver, String name) {
        return resolver.getResource("classpath:templates/" + name + ".html").exists();
    }

    /**
     * 템플릿 조각에서 태그와 주석을 뺀 글만 읽는다.
     *
     * @param resolver 리소스 탐색기
     * @param name     {@code templates/} 아래의 이름 (확장자 없이)
     * @return 본문 글. 읽지 못하면 빈 글자이고 검증 오류로 남는다
     */
    private String text(ResourcePatternResolver resolver, String name) {
        try {
            String html = resolver.getResource("classpath:templates/" + name + ".html")
                    .getContentAsString(StandardCharsets.UTF_8);
            return HtmlUtils.htmlUnescape(html.replaceAll("(?s)<!--.*?-->|<[^>]*>", " ").replaceAll("\\s+", " "));
        } catch (IOException e) {
            errors.add("templates/" + name + ": " + e.getMessage());
            return "";
        }
    }

    /**
     * 이론 본문과 그림 단계 설명의 글을 돌려준다.
     *
     * @return 이론 주소와 태그를 뺀 글
     */
    public Map<String, String> texts() {
        return Map.copyOf(texts);
    }

    /**
     * 개념에 2.5D 그림과 단계 조각이 있는지 본다. 글과 문제만 있는 개념은 없다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 그림이 있으면 true
     */
    public boolean hasFigure(String subject, String concept) {
        return figures.contains(subject + "/" + concept);
    }

    /**
     * 개념의 이론 페이지를 찾는다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 이론 페이지. 없으면 빈 값
     */
    public Optional<ContentTopic> topic(String subject, String concept) {
        return Optional.ofNullable(topics.get(ContentTopic.key(subject, concept)));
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
     * 모의고사 한 회를 찾는다.
     *
     * @param n 회차
     * @return 모의고사. 없으면 빈 값
     */
    public Optional<ContentMock> mock(int n) {
        return Optional.ofNullable(mocks.get(n));
    }

    /**
     * 있는 모의고사 회차를 돌려준다.
     *
     * @return 회차 목록 (오름차순)
     */
    public List<Integer> mockNumbers() {
        return List.copyOf(mocks.keySet());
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
     * 자격증의 3주 계획을 돌려준다.
     *
     * @param cert 자격증 키
     * @return 계획. 아직 없으면 빈 값
     */
    public Optional<ContentPlan> plan(String cert) {
        return Optional.ofNullable(plans.get(cert));
    }

    /**
     * 이론 페이지가 드는 자격증을 돌려준다. 문제에 적힌 자격증을 모은 것이다.
     *
     * @param topic 이론 페이지
     * @return 자격증 키
     */
    public Set<String> certs(ContentTopic topic) {
        Set<String> certs = new TreeSet<>();
        quizzes.get(topic.subject() + "/" + topic.concept()).questions()
                .forEach(question -> certs.addAll(question.certs()));
        return certs;
    }

    /**
     * 학습 계획을 읽고 Day 순번, 과목, 이론과 풀 것의 연결을 검사한다.
     *
     * @param resolver     리소스 탐색기
     * @param mapper       JSON 매퍼
     * @param loadedTopics 읽은 이론 페이지
     * @param loadedMocks  읽은 모의고사
     */
    private void readPlans(ResourcePatternResolver resolver, JsonMapper mapper,
                           Map<String, ContentTopic> loadedTopics, Map<Integer, ContentMock> loadedMocks) {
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
                                .allMatch(concept -> loadedTopics.containsKey(ContentTopic.key(day.subject(), concept)));
                        boolean tasksOk = day.tasks().stream().allMatch(task -> task.equals("wrong")
                                || task.equals("cbt") || task.matches("cbt-(" + SubjectSlugs.PATTERN + ")")
                                || loadedMocks.values().stream().anyMatch(mock ->
                                        mock.cert().equals(plan.cert()) && task.equals("mock-" + mock.n())));
                        if (day.n() != i + 1 || !subjectOk || !conceptsOk || !tasksOk) {
                            errors.add("plan/" + plan.cert() + ": Day " + day.n()
                                    + " 의 순번, 과목, 개념, 풀 것이 틀립니다");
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
     * 모의고사를 읽고 회차, 과목, 개념 연결, 문제 id 를 검사한다.
     *
     * @param resolver      리소스 탐색기
     * @param mapper        JSON 매퍼
     * @param loadedTopics  읽은 이론 페이지
     * @param loadedQuizzes 읽은 문제 묶음. 모의고사 문제 id 가 이 안의 id 와 겹치면 안 된다
     * @return 회차로 색인한 모의고사
     */
    private Map<Integer, ContentMock> readMocks(ResourcePatternResolver resolver, JsonMapper mapper,
                                                Map<String, ContentTopic> loadedTopics,
                                                Map<String, ContentQuiz> loadedQuizzes) {
        Map<Integer, ContentMock> result = new TreeMap<>();
        Set<String> ids = new HashSet<>();
        loadedQuizzes.values().forEach(quiz -> quiz.questions().forEach(question -> ids.add(question.id())));
        try {
            for (Resource resource : resolver.getResources("classpath*:content/mock/*.json")) {
                String file = resource.getFilename();
                try (InputStream input = resource.getInputStream()) {
                    ContentMock mock = mapper.readValue(input, ContentMock.class);
                    result.put(mock.n(), mock);
                    validateMock(file, mock, loadedTopics, ids);
                } catch (RuntimeException e) {
                    errors.add("mock/" + file + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            errors.add("모의고사 폴더를 읽지 못했습니다 (" + e.getMessage() + ")");
        }
        return result;
    }

    /**
     * 모의고사 한 회의 파일 이름, 자격증, 과목, 개념 연결, 문제 id 를 검사한다.
     *
     * @param file         파일 이름
     * @param mock         읽은 모의고사
     * @param loadedTopics 읽은 이론 페이지
     * @param ids          이미 쓴 문제 id. 이 회차의 문제 id 를 더해 간다
     */
    private void validateMock(String file, ContentMock mock, Map<String, ContentTopic> loadedTopics,
                              Set<String> ids) {
        if (!file.equals(mock.n() + ".json") || !SiteNav.CERTS.containsKey(mock.cert())) {
            errors.add("mock/" + file + ": 파일 이름은 회차와, cert 는 자격증 키와 같아야 합니다");
        }
        Set<String> subjects = new HashSet<>();
        for (ContentMock.Section section : mock.sections()) {
            if (!section.subject().matches(SubjectSlugs.PATTERN) || !subjects.add(section.subject())) {
                errors.add("mock/" + file + ": 과목이 틀리거나 겹칩니다: " + section.subject());
            }
            for (ContentQuestion question : section.questions()) {
                if (question.concept() == null
                        || !loadedTopics.containsKey(ContentTopic.key(section.subject(), question.concept()))) {
                    errors.add("mock/" + file + ": " + question.id() + " 의 개념이 이론 페이지에 없습니다");
                }
                if (!ids.add(question.id())) {
                    errors.add("mock/" + file + ": 문제 id 가 겹칩니다: " + question.id());
                }
            }
        }
    }

    /**
     * 폴더 아래의 JSON 을 모두 읽는다.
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