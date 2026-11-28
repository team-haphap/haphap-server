package org.sopt.haphap.global.util;

import java.util.Set;

public class ForbiddenWords {
    // TODO.운영팀에서 금칙어 목록 확정 후 추가
    private static final Set<String> WORDS = Set.of();

    private ForbiddenWords(){}
    public static boolean contains(String nickname) {
        for (String word : WORDS) {
            if (nickname.contains(word)) return true;
        }
        return false;
    }
}