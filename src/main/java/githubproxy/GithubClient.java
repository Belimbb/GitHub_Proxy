package githubproxy;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@Component
public class GithubClient {
    private final RestTemplate restTemplate;
    private final String baseUrl;

    public GithubClient(RestTemplate restTemplate, @Value("${github.api.url}") String baseUrl) {
        this.restTemplate = restTemplate;
        this.baseUrl = baseUrl;
    }

    public List<GithubRepoDto> getUserRepos(String username) {
        String url = String.format("%s/users/%s/repos", baseUrl, username);
        try {
            ResponseEntity<GithubRepoDto[]> resp = restTemplate.getForEntity(url, GithubRepoDto[].class);
            return Arrays.asList(resp.getBody() == null ? new GithubRepoDto[0] : resp.getBody());
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new GithubUserNotFoundException("User not found");
            }
            throw e;
        }
    }

    public List<GithubBranchDto> getBranches(String owner, String repo) {
        String url = String.format("%s/repos/%s/%s/branches", baseUrl, owner, repo);
        try {
            ResponseEntity<GithubBranchDto[]> resp = restTemplate.getForEntity(url, GithubBranchDto[].class);
            return Arrays.asList(resp.getBody() == null ? new GithubBranchDto[0] : resp.getBody());
        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
                return List.of();
            }
            throw e;
        }
    }
}

