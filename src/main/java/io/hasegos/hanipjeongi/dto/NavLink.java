package io.hasegos.hanipjeongi.dto;

/**
 * 메뉴 · 바닥글에 쓰는 링크 하나.
 *
 * @param label 보이는 글
 * @param href  주소
 */
public record NavLink(String label, String href) {
}