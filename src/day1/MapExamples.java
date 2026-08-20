package day1;

import java.util.*;

public class MapExamples {
    public static void main(String[] args) {
        // ne dozvoluva duplikati klucevi
        // hash, tree, linked - ista logika kako kaj setovi samo sto se odnesuva samo na KLUCOT
        Map<String, Double> hashMap = new HashMap<>(); // ne e biten redosledot
        Map<String, Double> treeMap = new TreeMap<>(); // cuva sortirani
        Map<String, Double> linkedHashMap = new LinkedHashMap<>(); // cuva po redosled na vnesuvanje


        // map.put(key, value)
        // map.get(key) -> value

        hashMap.put("231136", 9.51);
        hashMap.put("231133", 9.01);
        hashMap.put("231017", 8.51);

        treeMap.put("231136", 9.01);
        treeMap.put("231133", 9.51);
        treeMap.put("231017", 8.51);

        linkedHashMap.put("231136", 9.01);
        linkedHashMap.put("231133", 9.51);
        linkedHashMap.put("231017", 8.51);

        for (String key : hashMap.keySet()){
            double value = hashMap.get(key);
            System.out.println("Key: " + key + " - value: " + value);
        }


        // ako sakame da vneseme vo lista od vrednosti
        Map<String, List<Integer>> map = new HashMap();
        // prvo proveri dali klucot postoi
        if (!map.containsKey("231136")) {
            // ako ne postoi, dodadi prazna lista
            map.put("231136", new ArrayList<>());
        }

        // vo ovoj moment sigurno postoi listata, mozeme da ja zememe i da dodavame vrednosti vo nea
        List<Integer> list = map.get("231136");
        list.add(8);


    }
}
