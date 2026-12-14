package be.pxl.activity.service;
import be.pxl.activity.api.dto.DisneyApiResponse;
public interface DisneyApiService {
    DisneyApiResponse.DisneyCharacterData findExactCharacterByName(String figureName);
}