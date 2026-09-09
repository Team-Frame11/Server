package kr.hs.dgsw.itdaserver.global.crawl.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AnimalListItem {

    @JsonProperty("notify_number")
    public String notifynumber;
}
