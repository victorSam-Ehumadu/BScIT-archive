import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class Question3 {
    public static void main(String[] args) {
        
        ArrayList<Integer> numbers = new ArrayList<>();

        // (i) Add prices to the ArrayList using addAll
        Collections.addAll(numbers, 60, 80, 80, 40, 48, 98, 80, 75, 30, 40, 60, 50, 60, 80, 75);

        // (ii) Find frequency of each number using hashmaps
        HashMap<Integer, Integer> frequencyMap = new HashMap<>();
        for (int num : numbers) {
            frequencyMap.put(num, Collections.frequency(numbers, num));
        }
        System.out.println("Frequency of each number: " + frequencyMap);

        // (iii) Remove all numbers less than 50 using removeIf
        numbers.removeIf(n -> n < 50);

        // (iv) Print maximum and minimum elements using isEmpty, min and max
        if (!numbers.isEmpty()) {
            int max = Collections.max(numbers);
            int min = Collections.min(numbers);
            System.out.println("Maximum element: " + max);
            System.out.println("Minimum element: " + min);
        }

        // (v) Print all remaining prices sorted in descending order using sort and reverseOrder
        numbers.sort(Collections.reverseOrder());
        System.out.println("Remaining prices in descending Order: " + numbers);
    }
}