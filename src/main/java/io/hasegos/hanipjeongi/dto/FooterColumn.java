package io.hasegos.hanipjeongi.dto;

import java.util.List;

/**
 * 바닥글의 링크 열 하나.
 *
 * @param title 열 제목
 * @param links 링크 목록
 */
public record FooterColumn(String title, List<NavLink> links) {
}