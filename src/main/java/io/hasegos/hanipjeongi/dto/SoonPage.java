package io.hasegos.hanipjeongi.dto;

/**
 * 아직 없는 화면의 "준비 중" 정보.
 *
 * @param title   화면 제목
 * @param current 머리말에서 표시할 메뉴 이름
 */
public record SoonPage(String title, String current) {
}