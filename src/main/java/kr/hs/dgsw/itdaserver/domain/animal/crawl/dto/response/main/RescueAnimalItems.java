package kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.main;

import com.fasterxml.jackson.annotation.JsonProperty;


public record RescueAnimalItems(

        @JsonProperty("items")  RescueAnimalItem items,

        @JsonProperty("numOfRows")
        int numOfRows,

        @JsonProperty("pageNo")
        int pageNo,

        @JsonProperty("totalCount")
        int totalCount
        ) {
}
