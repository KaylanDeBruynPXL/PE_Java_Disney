package be.pxl.activity.service.impl;

import be.pxl.activity.api.dto.DisneyApiResponse;
import be.pxl.activity.exception.InvalidInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

public class DisneyApiServiceImplTest {

    private MockRestServiceServer mockServer;
    private DisneyApiServiceImpl disneyApiService;

    @BeforeEach
    public void setup() {
        RestClient.Builder builder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(builder).build();
        disneyApiService = new DisneyApiServiceImpl(builder.build());
    }

    @Test
    public void testFindExactCharacterByNameSuccess() {
        String json = """
                {
                  "data": [
                    { "_id": 3942, "name": "Lion (Mickey Mouse Works)", "parkAttractions": [] },
                    { "_id": 4703, "name": "Mickey Mouse", "parkAttractions": ["Fantasmic!", "World of Color"] }
                  ]
                }
                """;
        mockServer.expect(requestTo("https://api.disneyapi.dev/character?name=Mickey%20Mouse"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        DisneyApiResponse.DisneyCharacterData result = disneyApiService.findExactCharacterByName("Mickey Mouse");

        assertEquals(4703L, result.getId());
        assertEquals("Mickey Mouse", result.getName());
        assertEquals(2, result.getParkAttractions().size());
        mockServer.verify();
    }

    @Test
    public void testFindExactCharacterByNameNoExactMatchThrowsException() {
        String json = """
                {
                  "data": [
                    { "_id": 3942, "name": "Lion (Mickey Mouse Works)", "parkAttractions": [] }
                  ]
                }
                """;
        mockServer.expect(requestTo("https://api.disneyapi.dev/character?name=Mickey"))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        assertThrows(InvalidInputException.class, () -> disneyApiService.findExactCharacterByName("Mickey"));
        mockServer.verify();
    }

    @Test
    public void testFindExactCharacterByNameApiErrorThrowsException() {
        mockServer.expect(requestTo("https://api.disneyapi.dev/character?name=Mickey"))
                .andRespond(withServerError());

        assertThrows(InvalidInputException.class, () -> disneyApiService.findExactCharacterByName("Mickey"));
        mockServer.verify();
    }
}
