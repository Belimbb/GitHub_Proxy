package githubproxy;

//public class GithubRepoDto {
//    private String name;
//    private boolean fork;
//    private Owner owner;
//
//    public String getName() {
//        return name;
//    }
//
//    public void setName(String name) {
//        this.name = name;
//    }
//
//    public boolean isFork() {
//        return fork;
//    }
//
//    public void setFork(boolean fork) {
//        this.fork = fork;
//    }
//
//    public Owner getOwner() {
//        return owner;
//    }
//
//    public void setOwner(Owner owner) {
//        this.owner = owner;
//    }
//
//    public static class Owner {
//        private String login;
//
//        public String getLogin() {
//            return login;
//        }
//
//        public void setLogin(String login) {
//            this.login = login;
//        }
//    }
//}

public record GithubRepoDto(String name, boolean fork, Owner owner) {
    public record Owner(String login) {
    }
}

