package kr.hs.dgsw.itdaserver.global.crawl.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ShelterAnimalDetail {

    @JsonProperty("heartworm")
    public String heartworm;   // "미입력" 또는 값 있음

    @JsonProperty("parvo")
    public String parvo;

    @JsonProperty("corona")
    public String corona;

    @JsonProperty("measles")
    public String measles;
}
