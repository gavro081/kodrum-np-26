package bonus;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

class Product {
    String id;
    String name;
    int available;
    int price;
    int sold;

    public Product(String id, String name, int price, int available) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.available = available;
        sold = 0;
    }

    @Override
    public String toString() {
        return name + " | price=" + price + " | available=" + available + " | sold=" + sold;
    }
}

class Item {
    String id;
    String name;
    int quantity;
    int price;

    public Item(String id, String name, int quantity, int price) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    @Override
    public String toString() {
        return name + " x" + quantity + " (" + price + " each)";
    }
}

enum BasketStatus {
    ACTIVE, ORDERED, CANCELED
}

class Basket {
    String id;
    String userId;
    Map<String, Item> items;
    BasketStatus status;

    public Basket(String id, String userId) {
        this.id = id;
        this.userId = userId;
        this.items = new LinkedHashMap<>();
        this.status = BasketStatus.ACTIVE;
    }

    public void addItem(Item item) {
        items.put(item.id, item);
    }

    @Override
    public String toString() {
        return String.format("Basket %s (%s)\n%s", id, userId, items.values().stream().map(Item::toString).collect(Collectors.joining("\n")));
    }
}

class Order {
    String id;
    String userId;
    Map<String, Item> items;
    static int ORDER_ID = 1;

    public Order(String userId) {
        this.id = String.valueOf(ORDER_ID++);
        this.userId = userId;
        this.items = new LinkedHashMap<>();
    }

    public Order(Basket basket) {
        this.id = String.valueOf(ORDER_ID++);
        this.userId = basket.userId;
        this.items = new LinkedHashMap<>(basket.items);
    }

    int totalPrice() {
        int sum = 0;
        for (Item item : items.values()) {
            sum += item.price * item.quantity;
        }
        return sum;
    }

    @Override
    public String toString() {
        return String.format("Order %s (%s)\n%s\nTotal price: %d", id, userId, items.values().stream().map(Item::toString).collect(Collectors.joining("\n")), totalPrice());
    }
}

class OrderingSystem{
    Map<String, Product> products;
    Map<String, Basket> baskets;
    Map<String, List<Order>> ordersByUser;

    public OrderingSystem() {
        this.products = new ConcurrentHashMap<>();
        this.baskets = new ConcurrentHashMap<>();
        this.ordersByUser = new ConcurrentHashMap<>();
    }

    void addProduct(String id, String name, int price, int available){
        Product product = new Product(id, name, price, available);
        products.put(id, product);
    }

    void openBasket(String basketId, String userId){
        Basket basket = new Basket(basketId, userId);
        baskets.put(basketId, basket);
    }

    boolean addToBasket(String basketId, String productId, int quantity){
        Basket basket = baskets.get(basketId);
        Product product = products.get(productId);

        synchronized (product) {
            if (product.available < quantity) return false;
            product.available -= quantity;
        }
        // a -= b
        // a = a - b

        // step 1: read product.available
        // step 2: product.available - quantity;
        // step 3: product.available = product.available - quantity

        Item item = basket.items.get(productId);
        if (item != null) {
            item.quantity += quantity;
        } else {
            Item newItem = new Item(productId, product.name, quantity, product.price);
            basket.addItem(newItem);
        }


        return true;
    }

    void cancelBasket(String basketId){
        Basket basket = baskets.get(basketId);

        for (Item item : basket.items.values()){
            Product product = products.get(item.id);
            synchronized (product) {
                product.available += item.quantity;
            }
        }

        basket.status = BasketStatus.CANCELED;
    }

    void orderBasket(String basketId){
        Basket basket = baskets.get(basketId);

        for (Item item : basket.items.values()){
            Product product = products.get(item.id);
            synchronized (product) {
                product.sold += item.quantity;
            }
        }

        basket.status = BasketStatus.ORDERED;
        Order order = new Order(basket);
        List<Order> orders = ordersByUser.getOrDefault(basket.userId, new ArrayList<>());
        orders.add(order);
        ordersByUser.put(basket.userId, orders);
    }

    Map<String, Integer> totalSpentByUser(){
        Map<String, Integer> answer = new HashMap<>();
        for (String userId : ordersByUser.keySet()){
            List<Order> orders = ordersByUser.get(userId);
            int sum = orders.stream().mapToInt(o -> o.totalPrice()).sum();
            answer.put(userId, sum);
        }
        return answer;
    }

    void printOrdersOfUser(String userId){
        List<Order> orders = ordersByUser.getOrDefault(userId, new ArrayList<>());
        orders.stream()
                .sorted(Comparator.comparing((Order o) -> o.totalPrice()).reversed())
                .forEach(System.out::println);
    }

    void basketStatsPerUsers(){
        Map<String, Integer> active = new HashMap<>();
        Map<String, Integer> canceled = new HashMap<>();
        Map<String, Integer> ordered = new HashMap<>();

        Set<String> userIds = baskets.values().stream()
                .map(b -> b.userId).collect(Collectors.toSet());

//        baskets.values().stream()
//                .map(b -> b.userId).distinct().collect(Collectors.toList())

        for (Basket basket : baskets.values()){
            if (basket.status.equals(BasketStatus.ACTIVE)){
                int userCount = active.getOrDefault(basket.userId, 0);
                active.put(basket.userId, userCount + 1);
            }
            else if (basket.status.equals(BasketStatus.CANCELED)){
                int userCount = canceled.getOrDefault(basket.userId, 0);
                canceled.put(basket.userId, userCount + 1);
            }
            else if (basket.status.equals(BasketStatus.ORDERED)){
                int userCount = ordered.getOrDefault(basket.userId, 0);
                ordered.put(basket.userId, userCount + 1);
            }
        }

        for (String userId : userIds){
            System.out.println("User: " + userId );
            System.out.println("  ACTIVE: " + active.getOrDefault(userId, 0));
            System.out.println("  ORDERED: " + ordered.getOrDefault(userId, 0));
            System.out.println("  CANCELED: " + canceled.getOrDefault(userId, 0));
        }
    }

    Product getProduct(String productId){
        return products.get(productId);
    }

}

/* ===================== TEST ===================== */

public class OrderingSystemTest {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        OrderingSystem system = new OrderingSystem();

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty()) continue;

            String[] parts = line.split("\\s+");
            String command = parts[0];

            switch (command) {

                case "ADD_PRODUCT": {
                    String id = parts[1];
                    String name = parts[2];
                    int price = Integer.parseInt(parts[3]);
                    int available = Integer.parseInt(parts[4]);
                    system.addProduct(id, name, price, available);
                    break;
                }

                case "OPEN_BASKET": {
                    String basketId = parts[1];
                    String userId = parts[2];
                    system.openBasket(basketId, userId);
                    break;
                }

                case "ADD_TO_BASKET": {
                    String basketId = parts[1];
                    String productId = parts[2];
                    int quantity = Integer.parseInt(parts[3]);

                    system.addToBasket(basketId, productId, quantity);

                    break;
                }

                case "CANCEL_BASKET": {
                    String basketId = parts[1];
                    system.cancelBasket(basketId);
                    break;
                }

                case "ORDER_BASKET": {
                    String basketId = parts[1];
                    system.orderBasket(basketId);
                    break;
                }

                case "GET_PRODUCT": {
                    System.out.println(system.getProduct(parts[1]));
                    break;
                }

                case "PRINT_ORDERS": {
                    String userId = parts[1];
                    System.out.println("Orders of user " + userId + ":");
                    system.printOrdersOfUser(userId);
                    break;
                }

                case "TOTAL_SPENT": {
                    system.totalSpentByUser().entrySet().stream().sorted(Map.Entry.comparingByValue()).forEach(entry -> System.out.println(entry.getKey() + ": " + entry.getValue()));
                    break;
                }

                case "BASKET_STATS": {
                    system.basketStatsPerUsers();
                    break;
                }
                case "CONCURRENT_VERIFY": {
                    int threads = Integer.parseInt(parts[1]);
                    int iterations = Integer.parseInt(parts[2]);
                    String productId = parts[3];

                    // initial stock snapshot (test-side)
                    int initialStock = system.products.get(productId).available;

                    // test-side counters (NO system involvement)
                    AtomicInteger adds =
                            new AtomicInteger(0);
                    AtomicInteger cancels =
                            new AtomicInteger(0);
                    AtomicInteger orders =
                            new AtomicInteger(0);

                    ExecutorService pool = Executors.newFixedThreadPool(threads);

                    for (int t = 0; t < threads; t++) {
                        final int threadId = t;

                        pool.submit(() -> {
                            for (int i = 0; i < iterations; i++) {
                                String basketId = "B_" + threadId + "_" + i;
                                String userId = "U_" + threadId;

                                system.openBasket(basketId, userId);

                                int q = 1 + (int) Math.ceil((Math.random() * 100));

                                boolean added = system.addToBasket(basketId, productId, q);
                                if (!added) {
                                    continue;
                                }

                                // track successful reservation
                                adds.addAndGet(q);

                                if (Math.random() < 0.9) {
                                    system.cancelBasket(basketId);
                                    cancels.addAndGet(q);
                                } else {
                                    system.orderBasket(basketId);
                                    orders.addAndGet(q);
                                }
                            }
                        });
                    }

                    pool.shutdown();
                    try {
                        pool.awaitTermination(1, TimeUnit.MINUTES);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }

                    Product p = system.products.get(productId);

                    int expectedReserved =
                            adds.get() - cancels.get() - orders.get();

                    int expectedAvailable =
                            initialStock - adds.get() + cancels.get();

                    boolean ok = true;

                    if (p.available != expectedAvailable) {
                        System.out.println("FAIL ❌: available mismatch");
                        ok = false;
                    }
                    if (p.sold != orders.get()) {
                        System.out.println("FAIL ❌: sold mismatch");
                        ok = false;
                    }
                    if (expectedReserved < 0) {
                        System.out.println("FAIL ❌: negative reserved (test logic error)");
                        ok = false;
                    }
                    if (p.available + p.sold + expectedReserved != initialStock) {
                        System.out.println("FAIL ❌: stock invariant violated");
                        ok = false;
                    }

                    if (ok) {
                        System.out.println("PASS ✅: state is consistent");
                    }

                    System.out.println("--------------------------------");

                    break;
                }


                case "END":
                    return;


                default:
                    System.out.println("Unknown command: " + command);
            }
        }
    }
}

