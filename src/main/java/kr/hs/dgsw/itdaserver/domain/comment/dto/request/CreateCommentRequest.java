package kr.hs.dgsw.itdaserver.domain.comment.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CreateCommentRequest(
        @NotBlank
        String content
) {
}
