package be.pxl.activity.service.impl;
import be.pxl.activity.api.dto.DisneyApiResponse;
import be.pxl.activity.exception.InvalidInputException;
import be.pxl.activity.service.DisneyApiService;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;
@Service
public class DisneyApiServiceImpl implements DisneyApiService {
    private static final String DISNEY_API_URL = "https://api.disneyapi.dev/character";
    private final RestClient restClient;
    public DisneyApiServiceImpl(RestClient restClient) {
        this.restClient = restClient;
    }
    @Override
    public DisneyApiResponse.DisneyCharacterData findExactCharacterByName(String figureName)
    {
        URI uri = UriComponentsBuilder.fromUriString(DISNEY_API_URL)
                .queryParam("name", figureName)
                .build()
                .encode()
                .toUri();
        try {
            DisneyApiResponse response = restClient.get()
                    .uri(uri)
                    .retrieve()
                    .body(DisneyApiResponse.class);
            if (response == null || response.getData() == null) {
                throw new InvalidInputException("No exact Disney character match found for: " + figureName);
            }
            return response.getData().stream()
                    .filter(character -> figureName.equals(character.getName()))
                    .findFirst()
                    .orElseThrow(() -> new InvalidInputException("No exact Disney character match found for: " + figureName));
        } catch (RestClientException e) {
            throw new InvalidInputException("Could not retrieve data from Disney API for: " +
                    figureName);
        }
    }
}