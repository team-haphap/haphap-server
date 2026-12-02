package org.sopt.haphap.global.util;

import lombok.RequiredArgsConstructor;
import org.sopt.haphap.domain.user.repository.UserRepository;
import org.sopt.haphap.domain.user.service.NicknamePolicy;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;


@Component
@RequiredArgsConstructor
public class NicknameAssigner {

    private final UserRepository userRepository;

    private static final List<String> BASE_POOL = NicknameCombiner.generatePool();

    private static final int MAX_SUFFIX = 99;
    private static final int MAX_RETRY_BASES = 50;

    public String assign() {
        List<Integer> baseOrder = shuffledIndices(BASE_POOL.size());
        int tryCount = Math.min(MAX_RETRY_BASES, baseOrder.size());

        for (int attempt = 0; attempt < tryCount; attempt++) {
            String base = BASE_POOL.get(baseOrder.get(attempt));

            // 이 base에 대한 모든 후보를 한 번에 구성
            List<String> candidates = buildCandidates(base);

            // 활성 유저 중 사용 중인 이름을 일괄 조회
            List<String> anonymousCandidates = candidates.stream()
                    .map(c -> NicknamePolicy.PREFIX + c)
                    .toList();
            Set<String> used = new HashSet<>(
                    userRepository.findActiveAnonymousNamesIn(anonymousCandidates)
            );

            // 랜덤 순서대로 첫 번째 미사용 후보 반환
            for (String candidate : candidates) {
                String anonymousName = NicknamePolicy.PREFIX + candidate;
                if (!used.contains(anonymousName)) {
                    return anonymousName;
                }
            }
        }
        // 풀 소진 시 폴백
        return NicknamePolicy.PREFIX + "유저"
                + ThreadLocalRandom.current().nextInt(100000, 999999);
    }

    private List<String> buildCandidates(String base) {
        List<String> candidates = new ArrayList<>();
        candidates.add(base);

        List<Integer> suffixes = shuffledRange(1, MAX_SUFFIX);
        for (int suffix : suffixes) {
            String suffixed = base + suffix;
            if (!ForbiddenWords.contains(suffixed)) {
                candidates.add(suffixed);
            }
        }
        return candidates;
    }

    private List<Integer> shuffledIndices(int size) {
        List<Integer> indices = new ArrayList<>(size);
        for (int i = 0; i < size; i++) indices.add(i);
        Collections.shuffle(indices, ThreadLocalRandom.current());
        return indices;
    }

    private List<Integer> shuffledRange(int from, int to) {
        List<Integer> range = new ArrayList<>(to - from + 1);
        for (int i = from; i <= to; i++) range.add(i);
        Collections.shuffle(range, ThreadLocalRandom.current());
        return range;
    }
}