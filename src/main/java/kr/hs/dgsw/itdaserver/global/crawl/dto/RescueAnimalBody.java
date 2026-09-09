package kr.hs.dgsw.itdaserver.global.crawl.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RescueAnimalBody {
    @JsonProperty("items")
    public RescueAnimalItems items;

    @JsonProperty("numOfRows")
    public int numOfRows;

    @JsonProperty("pageNo")
    public int pageNo;

    @JsonProperty("totalCount")
    public int totalCount;
}
