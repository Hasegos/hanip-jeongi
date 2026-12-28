package io.hasegos.hanipjeongi.controller;

import io.hasegos.hanipjeongi.dto.QuestionRate;
import io.hasegos.hanipjeongi.dto.TopicRate;
import io.hasegos.hanipjeongi.service.RateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 정답률 API.
 */
@RestController
@RequiredArgsConstructor
public class RateApiController {

    private final RateService rateService;

    /**
     * 문제마다의 정답률을 돌려준다.
     *
     * @return 문제 id 별 정답률
     */
    @GetMapping("/api/rates/questions")
    public Map<String, QuestionRate> questions() {
        return rateService.questionRates();
    }

    /**
     * 이론마다 딸린 문제와 정답률을 돌려준다.
     *
     * @return 이론 목록
     */
    @GetMapping("/api/rates/topics")
    public List<TopicRate> topics() {
        return rateService.topicRates();
    }
}