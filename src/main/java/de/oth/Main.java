package de.oth;

import de.oth.map.Map;

public class Main {

    public static Map map;

    public static void main(String[] args) {
        map = new Map("./src/main/resources/map2_oskar.map");
        // System.out.println(map.getField(4, 4));
        map.printMap();
    }
}
