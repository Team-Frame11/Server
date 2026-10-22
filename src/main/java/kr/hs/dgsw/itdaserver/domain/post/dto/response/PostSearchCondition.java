package kr.hs.dgsw.itdaserver.domain.post.dto.response;


public record PostSearchCondition(
        String period,
        String dateOrder,
        String location,
        String breed,
        String search,
        int page,
        int size
) {}
