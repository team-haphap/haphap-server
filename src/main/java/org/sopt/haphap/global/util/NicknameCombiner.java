package org.sopt.haphap.global.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class NicknameCombiner {

    private NicknameCombiner() {}

    public static List<String> generatePool() {
        Set<String> seen = new HashSet<>();
        List<String> pool = new ArrayList<>();

        // 앞말 1글자 + 뒷말 2글자
        for (String adj : NicknameWords.ADJECTIVES_1) {
            for (String noun : NicknameWords.NOUNS_2) {
                addIfValid(adj + noun, seen, pool);
            }
        }

        // 앞말 2글자 + 뒷말 1글자
        for (String adj : NicknameWords.ADJECTIVES_2) {
            for (String noun : NicknameWords.NOUNS_1) {
                addIfValid(adj + noun, seen, pool);
            }
        }

        return List.copyOf(pool);
    }

    private static void addIfValid(String nickname, Set<String> seen, List<String> pool) {
        if (seen.add(nickname) && !ForbiddenWords.contains(nickname)) {
            pool.add(nickname);
        }
    }
}