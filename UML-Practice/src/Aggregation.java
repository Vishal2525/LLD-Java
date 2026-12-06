
import java.util.*;

class Player {
    String name;

    Player(String name) {
        this.name = name;
    }
}

class Team {
    private List<Player> players=new ArrayList<>();

    Team(List<Player> players) {
        this.players = players;
    }

    public void show(){
        for (Player p: players){
            System.out.println(p.name);
        }
    }
}

public class Aggregation {
    public static void main(String[] args) {
        Player p1 = new Player("Virat");
        Player p2 = new Player("Rohit");
        Player p3 = new Player("Vishal");

        ArrayList<Player> playerList = new ArrayList<>();

        playerList.add(p1);
        playerList.add(p2);
        playerList.add(p3);

        Team team = new Team(playerList);
        team.show();
    }
    
}
