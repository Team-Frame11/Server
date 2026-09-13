package kr.hs.dgsw.itdaserver.global.crawl.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RescueAnimalItem {
    @JsonProperty("desertionNo") public String desertionNo;
    @JsonProperty("noticeNo") public String noticeNo;
    @JsonProperty("kindFullNm") public String kindFullNm;
    @JsonProperty("colorCd") public String colorCd;
    @JsonProperty("age") public String age;
    @JsonProperty("weight") public String weight;
    @JsonProperty("popfile1") public String popfile1;
    @JsonProperty("sexCd") public String sexCd;
    @JsonProperty("neuterYn") public String neuterYn;
    @JsonProperty("careNm") public String careNm;
    @JsonProperty("careTel") public String careTel;
    @JsonProperty("careAddr") public String careAddr;
    @JsonProperty("orgNm") public String orgNm;
    @JsonProperty("processState") public String processState;
    @JsonProperty("happenPlace") public String happenPlace;
    @JsonProperty("healthChk") public String healthChk;
}

