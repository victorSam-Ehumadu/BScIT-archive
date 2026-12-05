import java.util.*;

public class MovieNightPlaylist {
    public static void main(String[] args){

        ArrayList<String> playlist = new ArrayList<>();

        playlist.add("Panda".toUpperCase());
        playlist.add("Mutilator".toUpperCase());
        playlist.add("Wake Up Filthy".toUpperCase());
        playlist.add("Im Gone".toUpperCase());
        playlist.add("Non Stop".toUpperCase());

        for (String song : playlist) {
            System.out.println(song);
        }

        Scanner input = new Scanner(System.in);

        System.out.println("What movie do you want to remove from the playlist? ");
        String remove_movie = input.nextLine().toUpperCase();

        if (playlist.contains(remove_movie)){
            playlist.remove(remove_movie);
        } else {System.out.println("Movie does not exist in this playlist");}
        
        System.out.println(playlist);

        playlist.set(3,"Not afraid of the dark".toUpperCase());

        System.out.println(playlist);

        for (int i = 0; i < playlist.size(); i++){
            System.out.println(i+1 + ". " + playlist.get(i));
        }

        input.close();
    }
}
