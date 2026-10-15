package kr.hs.dgsw.itdaserver.domain.crud.dto.request;

import kr.hs.dgsw.itdaserver.domain.comment.domain.entity.ReportComment;

import java.util.ArrayList;
import java.util.List;

public record CommentRequest(
        List<CommentItemRequest> items
) {

    public static CommentRequest from(List<ReportComment> reportComments){
        List<CommentItemRequest> list = new ArrayList<>();
        for (ReportComment reportComment : reportComments){
            CommentItemRequest commentItemRequest = CommentItemRequest.from(reportComment);
            list.add(commentItemRequest);
        }

        return new CommentRequest(list);
    }
}
