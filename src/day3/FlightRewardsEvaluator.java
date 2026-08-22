package day3;

// package midterms.january;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

class Flight {
    private String destination;
    private int miles;

    public Flight(String destination, int miles) {
        this.destination = destination;
        this.miles = miles;
    }

    public int getMiles() {
        return miles;
    }

    public String getDestination() {
        return destination;
    }
}

class Passenger implements Comparable<Passenger>{
    private String id;
    private List<Flight> flights;

    public Passenger(String id, List<Flight> flights) {
        this.id = id;
        this.flights = flights;
    }

    public String getId() {
        return id;
    }

    public List<Flight> getFlights() {
        return flights;
    }

    public int totalMiles(){
        return flights.stream().mapToInt(f -> f.getMiles()).sum();
    }

    public int totalDestinations(){
        return flights.size();
    }

    @Override
    public int compareTo(Passenger o) {
        int myTotalMiles = this.totalMiles();
        int otherTotalMiles = o.totalMiles();
        int diff = Integer.compare(myTotalMiles, otherTotalMiles);
        if (diff != 0) return -diff;
        return id.compareTo(o.id);
    }
}

public class FlightRewardsEvaluator {
    Map<String, Passenger> passengerMap;

    FlightRewardsEvaluator(){
        passengerMap = new HashMap<>();
    }

    public void loadFlights(InputStream is) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        String line;
        while ((line = br.readLine()) != null){
            if (line.equals("---")) return;
            // p1 PARIS:1200 ROME:800 ROME:800 ROME:800 ROME:800 ...
            String []parts = line.split("\\s+");
            String passengerId = parts[0];
            List<Flight> flights = new ArrayList<>();
            for (int i = 1; i < parts.length; i++) {
                // parts[i] = PARIS:1200
                // destination:miles
                String[] flightParts = parts[i].split(":");
                String destination = flightParts[0];
                int miles = Integer.parseInt(flightParts[1]);
                Flight flight = new Flight(destination, miles);
                flights.add(flight);
            }
            passengerMap.put(passengerId, new Passenger(passengerId, flights));

        }
    }

    public void printPassengers(OutputStream os) {
        PrintWriter pw = new PrintWriter(new OutputStreamWriter(os));
        passengerMap.values()
                .stream().sorted()
                .forEach(p -> pw.println(
                        String.format("Passenger [%s] totalMiles [%d] destinations [%d]",
                                p.getId(), p.totalMiles(), p.totalDestinations())
                ));
        pw.flush();
    }

    public Map<String, Integer> groupByDestination() {
        // Методот враќа мапа во која клуч е дестинацијата,
        // а вредност е бројот на патници кои имаат барем еден лет до таа дестинација.
        // Мапата е сортирана според дестинацијата, во растечки редослед.
        Map<String, Integer> answerMap = new TreeMap<>();
        // PARIS - 2
        // LONDON - 1
        // Madrid - 1

        // filip - London, Paris
        // marko - Paris, Madrid


        for (Passenger passenger : passengerMap.values()){
            for (Flight flight : passenger.getFlights()){
//                Integer i = answer.get(flight.getDestination());
//                if (i == null){
//                    i = 0;
//                }
                int total = answerMap.getOrDefault(flight.getDestination(), 0);
                int newTotal = total + 1;
                answerMap.put(flight.getDestination(), newTotal);
            }
        }

        return answerMap;
    }

    static void wtf(Scanner sc) throws FileNotFoundException {
        PrintWriter pw = new PrintWriter(new FileOutputStream("data.txt"));
        while (sc.hasNextLine()){
            String line = sc.nextLine();
            if (line.equals("---")){
                break;
            }
            pw.println(line);
        }
        pw.flush();
    }


    public static void main(String[] args) throws Exception {
        FlightRewardsEvaluator evaluator = new FlightRewardsEvaluator();

        Scanner sc = new Scanner(System.in);
        wtf(sc);

        evaluator.loadFlights(new FileInputStream("data.txt"));

        PrintWriter pw = new PrintWriter(new OutputStreamWriter(System.out, StandardCharsets.UTF_8));

        String command = sc.nextLine();
        switch (command) {
            case "PRINT":
                evaluator.printPassengers(System.out);
                break;

            case "GROUP":
                evaluator.groupByDestination().forEach((dest, cnt) ->
                        pw.printf("Destination [%s] passengers [%d]%n", dest, cnt));
                pw.flush();
                break;

            default:
                pw.println("Invalid command");
                pw.flush();
                break;
        }
    }

}
