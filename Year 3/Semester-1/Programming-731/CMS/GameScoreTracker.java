public class GameScoreTracker {
    public static void main(String[] args) {
        int scores[] = {10, 20, 30, 40, 50};

        int max = scores[0];

        for (int i = 1; i < scores.length; i++) {
            if (scores[i] > max){
                max = scores[i];
            }

        }

        System.out.println("Highest Score: " + max);

        int min = scores[0];

        for (int x = 1; x < scores.length; x++) {
            if (scores[x] < min) {
                min = scores[x];
            }
        }

        System.out.println("Lowest Score: " + min);

        int sum = 0;

        for (int a = 0; a < scores.length; a++) {
            sum = sum + scores[a]; 
        }

        int average = sum/scores.length;

        System.out.println("Average: " + average);
    }
}
