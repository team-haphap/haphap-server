package org.sopt.haphap.domain.passcard.dto.response;

import java.util.List;
import org.sopt.haphap.domain.registration.dto.response.PassCardResponse;

public record UnconfirmedPassCardListResponse(
        List<PassCardResponse> passCards,
        boolean hasExpiredUnconfirmedCards
) {
    public static UnconfirmedPassCardListResponse of(
            List<PassCardResponse> passCards,
            boolean hasExpiredUnconfirmedCards) {
        return new UnconfirmedPassCardListResponse(passCards, hasExpiredUnconfirmedCards);
    }
}