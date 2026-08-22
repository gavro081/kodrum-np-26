package day3;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

class Article {

    private final String category;
    private final String author;
    private final String content;
    private final LocalDateTime timestamp;

    public Article(String category, String author, String content, LocalDateTime timestamp) {
        this.category = category;
        this.author = author;
        this.content = content;
        this.timestamp = timestamp;
    }

    public String getCategory() {
        return category;
    }

    public String getAuthor() {
        return author;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}

interface NewsObserver {
    void update(Article article);
}

class User implements NewsObserver {
    private String username;
    private Set<String> categorySubscriptions = new HashSet<>();
    private Set<String> authorSubscriptions = new HashSet<>();
    // opcija 1 e da koristime TreeSet:
    //      - a) implementirano compareTo metoda vo Article
    //      - b) vo konstruktorot na new TreeSet vo zagradite da stavime comparator


//    private Set<Article> receivedArticles = new TreeSet<>(Comparator.comparing(a -> a.getTimestamp()));

    // opcija 2 e da koristime lista i pred da printame da gi sortirame
    private List<Article> receivedArticles = new ArrayList<>();


    public User(String username) {
        this.username = username;
    }

    void subscribeToCategory(String categoryName){
        categorySubscriptions.add(categoryName);
    }

    void unsubscribeFromCategory(String categoryName){
        categorySubscriptions.remove(categoryName);
    }

    void subscribeToAuthor(String authorName){
        authorSubscriptions.add(authorName);
    }

    void unsubscribeFromAuthor(String authorName){
        authorSubscriptions.remove(authorName);
    }

    @Override
    public void update(Article article) {
        if (categorySubscriptions.contains(article.getCategory()) || authorSubscriptions.contains(article.getAuthor())){
            receivedArticles.add(article);
        }
    }

    void printArticles(){
        System.out.println("News for user: " + username);
        List<Article> sortedArticles = receivedArticles
                .stream()
                .sorted(Comparator.comparing(a -> a.getTimestamp()))
                .collect(Collectors.toList());
        for (Article article : sortedArticles){
            System.out.println(String.format("[%s] %s - %s",
                    article.getTimestamp(), article.getAuthor(), article.getCategory()));
            System.out.println(article.getContent());
        }
    }
}


class NewsSystem{
    private List<String> categoryNames;
    private List<String> authorNames;
    private Map<String, User> users;

    public NewsSystem(List<String> categoryNames, List<String> authorNames){
        this.categoryNames = categoryNames;
        this.authorNames = authorNames;
        this.users = new HashMap<>();
    }

    public void addUser(String username){
        User user = new User(username);
        users.put(username, user);
    }

    public void subscribeUserToCategory(String username, String categoryName){
        User user = users.get(username);
        user.subscribeToCategory(categoryName);
    }

    public void unsubscribeUserFromCategory(String username, String categoryName){
        User user = users.get(username);
        user.unsubscribeFromCategory(categoryName);
    }

    public void subscribeUserToAuthor(String username, String authorName){
        User user = users.get(username);
        user.subscribeToAuthor(authorName);
    }

    public void unsubscribeUserFromAuthor(String username, String authorName){
        User user = users.get(username);
        user.unsubscribeFromAuthor(authorName);
    }

    public void publishArticle(Article article){
        for (User user : users.values()){
            user.update(article);
        }
    }

    public void printNewsForUser(String username){
        User user = users.get(username);
        user.printArticles();
    }
}

public class NewsSystemTest {

    public static void main(String[] args) {

        // Hardcoded categories and authors
        List<String> categories = List.of(
                "Technology", "Sports", "Politics", "Health", "Science",
                "Business", "Education", "Culture", "Travel", "Entertainment"
        );

        List<String> authors = List.of(
                "MartinFowler", "JohnDoe", "AliceSmith", "BobBrown", "JaneMiller"
        );

        NewsSystem system = new NewsSystem(categories, authors);

        Scanner sc = new Scanner(System.in);

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+", 2);
            String command = parts[0];

            switch (command) {

                case "ADD_USER":
                    system.addUser(parts[1]);
                    break;

                case "SUBSCRIBE_CATEGORY": {
                    String[] p = parts[1].split("\\s+");
                    system.subscribeUserToCategory(p[0], p[1]);
                    break;
                }

                case "UNSUBSCRIBE_CATEGORY": {
                    String[] p = parts[1].split("\\s+");
                    system.unsubscribeUserFromCategory(p[0], p[1]);
                    break;
                }

                case "SUBSCRIBE_AUTHOR": {
                    String[] p = parts[1].split("\\s+");
                    system.subscribeUserToAuthor(p[0], p[1]);
                    break;
                }

                case "UNSUBSCRIBE_AUTHOR": {
                    String[] p = parts[1].split("\\s+");
                    system.unsubscribeUserFromAuthor(p[0], p[1]);
                    break;
                }

                case "PUBLISH": {
                    // format:
                    // PUBLISH <category> <author> <timestamp> <content>
                    String[] p = parts[1].split("\\s+", 4);
                    Article article = new Article(
                            p[0],
                            p[1],
                            p[3],
                            LocalDateTime.parse(p[2])
                    );
                    system.publishArticle(article);
                    break;
                }

                case "PRINT":
                    system.printNewsForUser(parts[1]);
                    break;
            }
        }
    }
}




