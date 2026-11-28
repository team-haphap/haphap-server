package org.sopt.haphap.global.util;

import java.text.Normalizer;
import java.util.List;
import java.util.Set;

public final class NicknameWords {

    // 겹받침 종성 인덱스
    private static final Set<Integer> DOUBLE_JONGSUNG = Set.of(3, 5, 6, 9, 10, 11, 12, 13, 14, 15, 18);

    // 앞말: 형용사 어간 + 관형형 어미(-ㄴ, -은, -는) 결합 어절

    private static final List<String> RAW_ADJECTIVES_1 = List.of(
            "긴", "큰", "센", "쓴", "흰", "먼", "잔", "헌"
    );

    private static final List<String> RAW_ADJECTIVES_2 = List.of(
            "작은", "높은", "낮은", "빠른", "느린", "깊은", "가는", "하얀",
            "푸른", "검은", "마른", "둥근", "고운", "바른", "착한", "이른",
            "늦은", "적은", "다른", "예쁜", "짙은", "묵은", "진한", "연한",
            "힘찬", "선한", "고른", "곧은", "새로", "무른", "찬란", "어린"
    );

    // 뒷말: 명사 표제어

    private static final List<String> RAW_NOUNS_1 = List.of(
            "달", "별", "꽃", "숲", "빛", "강", "산", "돌", "풀", "눈",
            "비", "해", "밤", "새", "길", "말", "불", "물", "꿈", "봄",
            "곰", "용", "솔", "들", "벌", "콩", "잎", "뜸"
    );

    private static final List<String> RAW_NOUNS_2 = List.of(
            "토끼", "고래", "나무", "구름", "바다", "노을", "여우", "호수",
            "모래", "사슴", "보름", "매미", "오리", "참새", "까치", "나비",
            "개미", "소리", "바람", "가을", "겨울", "여름", "이슬", "호두",
            "버섯", "보리", "감자", "노루", "햇살", "하늘", "거미", "미소",
            "아침", "저녁", "우산", "무늬", "도깨", "안개", "파도", "수달"
    );


    public static final List<String> ADJECTIVES_1;
    public static final List<String> ADJECTIVES_2;
    public static final List<String> NOUNS_1;
    public static final List<String> NOUNS_2;

    static {
        ADJECTIVES_1 = filter(RAW_ADJECTIVES_1);
        ADJECTIVES_2 = filter(RAW_ADJECTIVES_2);
        NOUNS_1 = filter(RAW_NOUNS_1);
        NOUNS_2 = filter(RAW_NOUNS_2);
    }

    private NicknameWords() {}

    private static List<String> filter(List<String> raw) {
        return raw.stream()
                .map(w -> Normalizer.normalize(w, Normalizer.Form.NFC))
                .filter(NicknameWords::isCompleteHangul)
                .filter(w -> !hasAnyDoubleJongsung(w))
                .distinct()
                .toList();
    }

    private static boolean isCompleteHangul(String word) {
        if (word.isEmpty() || word.length() > 2) return false;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (ch < 0xAC00 || ch > 0xD7A3) return false;
        }
        return true;
    }

    private static boolean hasAnyDoubleJongsung(String word) {
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);
            if (ch >= 0xAC00 && ch <= 0xD7A3) {
                int jongsung = (ch - 0xAC00) % 28;
                if (DOUBLE_JONGSUNG.contains(jongsung)) return true;
            }
        }
        return false;
    }
}