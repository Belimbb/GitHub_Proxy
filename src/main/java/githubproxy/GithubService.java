package githubproxy;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class GithubService {
    private final GithubClient client;

    public GithubService(GithubClient client) {
        this.client = client;
    }

    public List<Repository> listNonForksWithBranches(String username) {
        var repos = client.getUserRepos(username);

        return repos.stream()
                .filter(r -> !r.fork())
                .map(r -> {
                    String owner = r.owner() != null ? r.owner().login() : null;
                    var branchesDto = client.getBranches(owner, r.name());
                    var branches = branchesDto.stream()
                            .map(b -> new Branch(b.name(), b.commit() != null ? b.commit().sha() : null))
                            .collect(Collectors.toList());
                    return new Repository(r.name(), owner, branches);
                })
                .collect(Collectors.toList());
    }
}

