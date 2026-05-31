package githubproxy;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class GithubProxyIntegrationTest {

    @Value("${local.server.port}")
    private int port;

    private static HttpServer server;

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) throws Exception {
        server = HttpServer.create(new InetSocketAddress(0), 0);

        // /users/someuser/repos -> returns two repos
        server.createContext("/users/someuser/repos", exchange -> {
            String reposBody = "["
                    + "{\"name\":\"repo1\",\"fork\":false,\"owner\":{\"login\":\"someuser\"}},"
                    + "{\"name\":\"repo2\",\"fork\":true,\"owner\":{\"login\":\"someuser\"}}"
                    + "]";
            byte[] bytes = reposBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });

        // /users/noexists/repos -> 404
        server.createContext("/users/noexists/repos", exchange -> {
            String body = "{\"message\":\"Not Found\"}";
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(404, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });

        // /repos/someuser/repo1/branches -> branches
        server.createContext("/repos/someuser/repo1/branches", exchange -> {
            String branchesBody = "["
                    + "{\"name\":\"main\",\"commit\":{\"sha\":\"sha-main\"}},"
                    + "{\"name\":\"dev\",\"commit\":{\"sha\":\"sha-dev\"}}"
                    + "]";
            byte[] bytes = branchesBody.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });

        server.start();
        int port = server.getAddress().getPort();
        registry.add("github.api.url", () -> "http://localhost:" + port);
    }

    private final org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();

    @AfterAll
    public static void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    private String localBase() {
        return "http://localhost:" + port;
    }

    @Test
    void should_return_non_fork_repos_with_branches() {
        String username = "someuser";

        String reposBody = "["
                + "{\"name\":\"repo1\",\"fork\":false,\"owner\":{\"login\":\"someuser\"}},"
                + "{\"name\":\"repo2\",\"fork\":true,\"owner\":{\"login\":\"someuser\"}}"
                + "]";

        String branchesBody = "["
                + "{\"name\":\"main\",\"commit\":{\"sha\":\"sha-main\"}},"
                + "{\"name\":\"dev\",\"commit\":{\"sha\":\"sha-dev\"}}"
                + "]";

        var resp = restTemplate.exchange(localBase() + "/users/" + username + "/repos", HttpMethod.GET, HttpEntity.EMPTY,
                new ParameterizedTypeReference<List<Repository>>() {});

        Assertions.assertEquals(HttpStatus.OK, resp.getStatusCode());
        List<Repository> list = resp.getBody();
        Assertions.assertNotNull(list);
        Assertions.assertEquals(1, list.size());
        Repository r = list.get(0);
        Assertions.assertEquals("repo1", r.getName());
        Assertions.assertEquals("someuser", r.getOwnerLogin());
        Assertions.assertEquals(2, r.getBranches().size());
        Assertions.assertEquals("main", r.getBranches().get(0).name());
        Assertions.assertEquals("sha-main", r.getBranches().get(0).lastCommitSha());
    }

    @Test
    void should_return_404_when_user_not_found() throws JsonProcessingException {
        String username = "noexists";

        try {
            restTemplate.exchange(localBase() + "/users/" + username + "/repos", HttpMethod.GET, HttpEntity.EMPTY,
                    new ParameterizedTypeReference<String>() {});
            Assertions.fail("Expected HttpClientErrorException.NotFound");
        } catch (org.springframework.web.client.HttpClientErrorException.NotFound ex) {
            Assertions.assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            String respBody = ex.getResponseBodyAsString();
            Assertions.assertNotNull(respBody);
            Assertions.assertTrue(respBody.toLowerCase().contains("not found") || respBody.toLowerCase().contains("user not found"));
        }
    }
}




