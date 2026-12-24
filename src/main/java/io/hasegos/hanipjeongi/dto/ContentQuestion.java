package io.hasegos.hanipjeongi.dto;

import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 유형 문제 하나.
 *
 * @param id          한 번 정하면 바꾸지 않는 문제 id
 * @param type        {@code ox}, {@code calc}, {@code concept}
 * @param certs       대상 자격증
 * @param frequent    자주 나오는 문제인지 여부
 * @param question    문제 글
 * @param choices     보기
 * @param answer      1부터 센 정답 보기 번호
 * @param explanation 해설
 * @param keys        계산기 키 순서 (공백 구분)
 * @param vizStep     이론 페이지 그림에서 이 풀이가 가리키는 단계 번호
 * @param steps       문제 전용 풀이 단계
 * @param concept     모의고사 문제가 가리키는 개념 이름 (이론 · 문제풀이 문제는 비운다)
 * @param source      해설의 근거(KEC 조항, 교재 단원). 개념 문제는 반드시 적는다
 */
public record ContentQuestion(String id, String type, List<String> certs, Boolean frequent, String question,
                              List<String> choices, int answer, String explanation, String keys, Integer vizStep,
                              List<ContentStep> steps, String concept, String source) {

    private static final Set<String> TYPES = Set.of("ox", "calc", "concept");
    private static final Set<String> CERTS = Set.of("craftsman", "industrial", "engineer");

    /**
     * 필수 값 · 문제 종류 · 자격증 · 정답 번호를 검사하고 빠진 값을 기본값으로 채운다.
     *
     * @throws IllegalArgumentException 종류 · 자격증 · 정답 번호가 틀리거나 개념 문제에 근거가 없을 때
     */
    public ContentQuestion {
        Objects.requireNonNull(id, "question.id");
        Objects.requireNonNull(question, id + ": question");
        certs = List.copyOf(Objects.requireNonNull(certs, id + ": certs"));
        choices = List.copyOf(Objects.requireNonNull(choices, id + ": choices"));
        frequent = Objects.requireNonNullElse(frequent, false);
        explanation = Objects.requireNonNullElse(explanation, "");
        keys = Objects.requireNonNullElse(keys, "");
        source = Objects.requireNonNullElse(source, "");
        steps = steps == null ? List.of() : List.copyOf(steps);
        if (type == null || !TYPES.contains(type)) {
            throw new IllegalArgumentException(id + ": type " + type);
        }
        if (!certs.stream().allMatch(CERTS::contains)) {
            throw new IllegalArgumentException(id + ": certs " + certs);
        }
        if (answer < 1 || answer > choices.size()) {
            throw new IllegalArgumentException(id + ": answer " + answer + " is out of range");
        }
        if ("concept".equals(type) && source.isBlank()) {
            throw new IllegalArgumentException(id + ": 개념 문제에 source(근거)가 없습니다");
        }
    }

    /**
     * 정답 보기의 글을 돌려준다.
     *
     * @return 정답 보기
     */
    public String answerText() {
        return choices.get(answer - 1);
    }

    /**
     * 풀이에 보일 계산기 키 순서를 돌려준다.
     *
     * @return 키 순서. 없으면 빈 글자
     */
    public String keySequence() {
        if (!keys.isEmpty()) {
            return keys;
        }
        return steps.stream().map(ContentStep::keys).filter(value -> !value.isEmpty()).findFirst().orElse("");
    }
}