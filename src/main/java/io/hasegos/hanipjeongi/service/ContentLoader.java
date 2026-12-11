package io.hasegos.hanipjeongi.service;

import io.hasegos.hanipjeongi.dto.ContentQuestion;
import io.hasegos.hanipjeongi.dto.ContentQuiz;
import io.hasegos.hanipjeongi.dto.ContentTopic;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * 앱을 시작할 때 {@code content/} 의 문제 · 이론 메타 파일을 모두 읽는다. 형식이 틀린 파일이 있으면 시작하지 않는다.
 */
@Component
public class ContentLoader {

    private final Map<String, ContentQuiz> quizzes = new TreeMap<>();
    private final Map<String, ContentQuestion> questions = new HashMap<>();
    private final Map<String, ContentTopic> topics = new TreeMap<>();

    /**
     * 문제 · 이론 메타 파일을 읽어 {@code 과목/개념} 으로 색인한다.
     *
     * @param jsonMapper JSON 변환기
     * @throws IOException 파일을 읽지 못할 때
     */
    public ContentLoader(JsonMapper jsonMapper) throws IOException {
        for (Resource resource : new PathMatchingResourcePatternResolver()
                .getResources("classpath*:content/quiz/*/*.json")) {
            try (InputStream input = resource.getInputStream()) {
                ContentQuiz quiz = jsonMapper.readValue(input, ContentQuiz.class);
                if (quizzes.put(quiz.subject() + "/" + quiz.concept(), quiz) != null) {
                    throw new IllegalStateException("같은 개념의 문제 파일이 둘 이상입니다: " + resource.getDescription());
                }
                for (ContentQuestion question : quiz.questions()) {
                    if (questions.put(question.id(), question) != null) {
                        throw new IllegalStateException("문제 id 가 겹칩니다: " + question.id());
                    }
                }
            }
        }
        for (Resource resource : new PathMatchingResourcePatternResolver()
                .getResources("classpath*:content/topics/*/*.json")) {
            try (InputStream input = resource.getInputStream()) {
                ContentTopic topic = jsonMapper.readValue(input, ContentTopic.class);
                if (topics.put(topic.subject() + "/" + topic.concept(), topic) != null) {
                    throw new IllegalStateException("같은 개념의 이론 메타가 둘 이상입니다: " + resource.getDescription());
                }
            }
        }
    }

    /**
     * 개념의 이론 페이지 메타를 찾는다.
     *
     * @param subject 과목 주소
     * @param concept 개념 이름
     * @return 메타. 없으면 빈 값
     */
    public Optional<ContentTopic> topic(String subject, String concept) {
        return Optional.ofNullable(topics.get(subject + "/" + concept));
    }

    /**
     * 모든 이론 페이지 메타를 과목 · 개념 순으로 돌려준다.
     *
     * @return 메타 목록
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
     * 모든 문제 묶음을 과목 · 개념 순으로 돌려준다.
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
}