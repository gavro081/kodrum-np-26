package day1;

public class StringExample {
    public static void main(String[] args) {
        String input = "filip;gavrilovski;21";
        String[] split = input.split(";");
//        split[0]: filip
//        split[1]: gavrilovski
//        split[2]: 21
        String name = split[0];
        String surname = split[1];


        String input2 = "filip         gavrilovski           21";
        String[] split2 = input2.split("\\s+");

        name = split2[0];
        surname = split2[1];
        int age = Integer.parseInt(split2[2]);

        // imeto filip gavrilovski ima 21 godina
        System.out.println("imeto " + name + " " + surname + " ima " + age + " godina");
        // kaj String.format
        // %s -> string
        // %d -> integer
        // %f -> float
        String newString = String.format("imeto %s %s ima %d godina", name, surname, age);
        System.out.println(newString);

        // (%.2f za zaokruzuvanje na 2 decimali)
        String decimal = String.format("%.2f", 9.8971443713798431);
        System.out.println(decimal);


        // filip gavrilovski
        // 21 godina
        System.out.println("filip gavrilovski \n21 godina");


        // filip -> Filip
        String f = "filip";
        f = f.replace('f', 'F');
        System.out.println(f);

        f = f.repeat(4);
        System.out.println(f);

        // filip
        // gavrilovski
        // 21
        StringBuilder sb = new StringBuilder();
        sb.append("filip\n");
        sb.append("gavrilovski");
        sb.append("\n");
        sb.append(21);
        String s = sb.toString();
//        System.out.println(s);


        // SUGS "Orce Nikolov"
        String string = "SUGS \"Orce Nikolov\"";
    }

}
