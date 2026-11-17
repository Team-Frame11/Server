package kr.hs.dgsw.itdaserver.domain.animal.crawl.dto.response.main;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;



@JsonIgnoreProperties(ignoreUnknown = true)
public record RescueAnimalInfo(

        @JsonProperty("desertionNo") String desertionNo,
        @JsonProperty("noticeNo") String noticeNo,
        @JsonProperty("noticeSdt") String noticeStartDate,
        @JsonProperty("kindFullNm") String kindFullNm,
        @JsonProperty("colorCd") String colorCd,
        @JsonProperty("age") String age,
        @JsonProperty("weight") String weight,
        @JsonProperty("popfile1") String popfile1,
        @JsonProperty("sexCd") String sexCd,
        @JsonProperty("neuterYn") String neuterYn,
        @JsonProperty("careNm") String careNm,
        @JsonProperty("careTel") String careTel,
        @JsonProperty("careAddr") String careAddr,
        @JsonProperty("orgNm") String orgNm,
        @JsonProperty("happenPlace") String happenPlace,
        @JsonProperty("healthChk") String healthChk,
        @JsonProperty("kindNm") String kindNm,
        @JsonProperty("upKindNm") String upKind,
        @JsonProperty("processState") String state


) {
}
