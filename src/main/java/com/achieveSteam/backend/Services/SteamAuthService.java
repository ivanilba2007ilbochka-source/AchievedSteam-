package com.achieveSteam.backend.Services;

import com.achieveSteam.backend.Entities.Repos.PlayerRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import org.springframework.http.HttpHeaders;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class SteamAuthService {
    @Autowired
    public PlayerService playerService;
    @Autowired
    public PlayerRepository playerRepository;
    @Value("${app.base-url}")
    private String baseUrl;
    private final RestTemplate restTemplate = new RestTemplate();

    private static final String STEAM_OPENID_URL = "https://steamcommunity.com/openid/login";
    private static final String OPENID_NS = "http://specs.openid.net/auth/2.0";
    private static final String IDENTIFIER_SELECT = "http://specs.openid.net/auth/2.0/identifier_select";
    private static final String CALLBACK_PATH = "/auth/steam/callback";
    private static final Pattern CLAIMED_ID_PATTERN =
            Pattern.compile("^https://steamcommunity\\.com/openid/id/(\\d{17})$");

    public String buildLoginUrl(){
        return UriComponentsBuilder.fromUriString(STEAM_OPENID_URL)
                .queryParam("openid.ns", OPENID_NS)
                .queryParam("openid.mode", "checkid_setup")
                .queryParam("openid.return_to", baseUrl + CALLBACK_PATH)
                .queryParam("openid.realm", baseUrl)
                .queryParam("openid.identity", IDENTIFIER_SELECT)
                .queryParam("openid.claimed_id", IDENTIFIER_SELECT)
                .build()
                .encode()
                .toUriString();
    }

    public Optional<String> verifyAndGetSteamId(HttpServletRequest request){

        if(!"id_res".equals(request.getParameter("openid.mode"))){
            return Optional.empty();
        }

        if(!(baseUrl + CALLBACK_PATH).equals(request.getParameter("openid.return_to"))){
            return Optional.empty();
        }

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        Map<String, String[]> params = request.getParameterMap();
        for (String name : params.keySet()){
            if (name.startsWith("openid.")){
                body.add(name, request.getParameter(name));
            }
        }
        body.set("openid.mode", "check_authentication");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        String response;
        try {
            response = restTemplate.postForObject(
                    STEAM_OPENID_URL,
                    new HttpEntity<>(body, headers),
                    String.class);
        } catch (RestClientException e){
            return Optional.empty();
        }

        if(response == null || !response.contains("is_valid:true")){
            return Optional.empty();
        }

        String claimedId = request.getParameter("openid.claimed_id");

        if (claimedId == null){
            return  Optional.empty();
        }

        Matcher matcher = CLAIMED_ID_PATTERN.matcher(claimedId);
        return matcher.matches() ? Optional.of(matcher.group(1)) : Optional.empty();
    }

    public void deleteUser (String steamId){
        playerRepository.delete(playerService.GETplayer(steamId));
    }
}
