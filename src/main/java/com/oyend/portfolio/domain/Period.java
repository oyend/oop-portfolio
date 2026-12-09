package com.oyend.portfolio.domain;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public record Period(YearMonth start, YearMonth end) {

    private static final DateTimeFormatter DISPLAY = DateTimeFormatter.ofPattern("yyyy.MM");

    public Period {
        if (start == null) {
            throw new InvalidPortfolioException("시작 시점은 필수입니다");
        }
        if (end != null && end.isBefore(start)) {
            throw new InvalidPortfolioException(
                    "종료가 시작보다 빠릅니다: " + start + " ~ " + end);
        }
    }

    /** JSON의 "2026-03" 같은 문자열로 생성. end가 null이면 진행 중 */
    public static Period parse(String start, String end) {
        try {
            YearMonth s = (start == null) ? null : YearMonth.parse(start);
            YearMonth e = (end == null) ? null : YearMonth.parse(end);
            return new Period(s, e);
        } catch (DateTimeParseException ex) {
            throw new InvalidPortfolioException("기간 형식이 잘못되었습니다(yyyy-MM): " + start + ", " + end);
        }
    }

    public boolean isOngoing() {
        return end == null;
    }

    /** 화면 표시: "2026.03 ~" / "2026.11" / "2026.10 ~ 2026.11" */
    public String display() {
        if (isOngoing()) return start.format(DISPLAY) + " ~";
        if (start.equals(end)) return start.format(DISPLAY);
        return start.format(DISPLAY) + " ~ " + end.format(DISPLAY);
    }
}