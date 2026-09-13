package kr.hs.dgsw.itdaserver.global.crawl.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AnimalDetail {

    @JsonProperty("image")
    public String photourl;

    @JsonProperty("sex")
    public String gender;

    @JsonProperty("s_breeds")
    public String breed;

    @JsonProperty("color")
    public String color;

    @JsonProperty("age")
    public String age;            // 원본: "2026(60일미만)(년생)" → 나중에 숫자만 뽑아서 Entity에 Int로 저장

    @JsonProperty("weight")
    public String weight;         // 원본: "3.98(Kg)" → 나중에 숫자만 뽑아서 Entity에 Float로 저장

    @JsonProperty("notify_number")
    public String number;

    @JsonProperty("find_location")
    public String location;

    @JsonProperty("shelter_name")
    public String center;

    @JsonProperty("office_name")
    public String organ;

    @JsonProperty("neutral")
    public String neutering;      // 원본: "Y"/"N" → 나중에 Boolean으로 변환

    @JsonProperty("shelter_tel")
    public String centernumber;


}
