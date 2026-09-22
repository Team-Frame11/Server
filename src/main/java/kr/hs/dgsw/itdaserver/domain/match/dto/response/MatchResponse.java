package kr.hs.dgsw.itdaserver.domain.match.dto.response;

import kr.hs.dgsw.itdaserver.domain.search.dto.response.SearchResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

@Getter
@Builder
@AllArgsConstructor
public class MatchResponse {

    private String feedback;
    private Page<SearchResponse> animals;

    public static MatchResponse of(String feedback, Page<SearchResponse> animals) {
        return MatchResponse.builder()
                .feedback(feedback)
                .animals(animals)
                .build();
    }
}
