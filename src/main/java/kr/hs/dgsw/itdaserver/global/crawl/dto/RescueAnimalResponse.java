package kr.hs.dgsw.itdaserver.global.crawl.dto;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RescueAnimalResponse {
    @JsonProperty("header")
    public RescueAnimalHeader header;

    @JsonProperty("body")
    public RescueAnimalBody body;
}
