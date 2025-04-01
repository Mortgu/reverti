package de.oth;

import de.oth.map.Map;
import de.oth.player.Player;

public class Main {

    public static Map map;

    public static void main(String[] args) {
        map = new Map("./maps/initialMaps/qr.map");
        Player p = new Player(1, map);
        p.findPlayerStones();
        p.printPlayerStones();
        p.findValidMoves();
        p.printValidMoves();
        //System.out.println(map.getField(4, 4));
        map.printMap();
    }
}
