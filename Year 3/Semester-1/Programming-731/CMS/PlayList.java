import java.util.Arrays;
import java.util.Random;

public class PlayList {
    public static void main(String[] args){

        String songName[] = {"song 1", "song 2", "song 3", "song 4"};
        
        System.out.println("Playlist Queue: ");
        System.out.println("________");
        for (int i = 0; i < songName.length; i++){
            System.out.println("|" + songName[i] + "|");
            System.out.println("________\n");
        }

        System.out.println("Playlist Queue (Reversed): ");
        System.out.println("________");
        for (int x = songName.length - 1; x >= 0; x--){
            System.out.println("|" + songName[x] + "|");
            System.out.println("________");
        }

        System.out.println("Playlist Queue (Shuffled): ");
        System.out.println("________");
        
        Random rand = new Random();
        
        for (int i = songName.length - 1; i > 0; i--) {
            int j = rand.nextInt(i + 1); // Pick random index from 0 to i
            // Swap songName[i] with songName[j]
            String temp = songName[i];
            songName[i] = songName[j];
            songName[j] = temp;
        }
        System.out.println(Arrays.toString(songName));
    }
}
