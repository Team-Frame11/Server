import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class ListCrawlTest {
    public static void main(String[] args) throws Exception{

        HttpClient client = HttpClient.newHttpClient();

        String url = "https://pawinhand.net/bridge/shelter/animal/recommended/condition"
                + "?shelter_name=%EC%83%81%EC%A3%BC%EC%8B%9C+%EB%8F%99%EB%AC%BC%EB%B3%B4%ED%98%B8%EC%84%BC%ED%84%B0"
                + "&city=%EA%B2%BD%EC%83%81%EB%B6%81%EB%8F%84"
                + "&country=%EC%83%81%EC%A3%BC%EC%8B%9C"
                + "&species=%EB%AA%A8%EB%93%A0+%EB%8F%99%EB%AC%BC"
                + "&breeds=%EC%A0%84%EC%B2%B4"
                + "&offset=0&limit=0";


        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("User-Agent", "Mozilla/5.0")
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        ObjectMapper mapper = new ObjectMapper();
        JsonNode animalListItemList = mapper.readTree(response.body());

        List<JsonNode> animalDetail = new ArrayList<>();

        for(JsonNode item : animalListItemList){
            String encodedId = URLEncoder.encode(item.path("notifynumber").asText(), StandardCharsets.UTF_8);
            String detailUrl = "https://pawinhand.net/bridge/animal/" + encodedId;

            HttpRequest detailRequest = HttpRequest.newBuilder()
                    .uri(URI.create(detailUrl))
                    .header("User-Agent", "Mozilla/5.0")
                    .GET()
                    .build();

            HttpResponse<String> detailResponse = client.send(detailRequest, HttpResponse.BodyHandlers.ofString());

            JsonNode detail = mapper.readTree(detailResponse.body());
            animalDetail.add(detail);

            System.out.println(detail.path("number").asText() + " / " + detail.path("breed").asText() + " / " + detail.path("color").asText());

            Thread.sleep(300);
        }

        System.out.println("총 " + animalDetail.size() + "마리 수집 완료");
    }
}
