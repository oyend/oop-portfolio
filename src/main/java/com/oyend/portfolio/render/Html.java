package com.oyend.portfolio.render;

final class Html {
    private Html() { }

    /** 데이터 속 &, <, >, " 가 HTML 태그로 해석되지 않도록 변환 */
    static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")      // & 를 가장 먼저
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}