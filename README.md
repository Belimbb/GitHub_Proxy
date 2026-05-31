# githubproxy

Simple Spring Boot proxy that exposes an endpoint to list a GitHub user's non-fork repositories with branches and last commit SHA.

Usage

- Build: ./gradlew build
- Run: ./gradlew bootRun

API

GET /users/{username}/repos

Response: 200 OK
[
  {
    "name": "repo-name",
    "ownerLogin": "owner",
    "branches": [
      { "name": "main", "lastCommitSha": "..." }
    ]
  }
]

If GitHub user does not exist, returns 404 with body:

{
  "status": 404,
  "message": "User not found"
}

Notes

- Uses GitHub v3 API endpoints internally.
- Tests are integration tests that use WireMock to emulate GitHub responses.
- No pagination, no security, no WebFlux.

