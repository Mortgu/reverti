package de.oth.utils;

import java.util.HashMap;

public class ArgumentUtilities {
    public static HashMap<String, String> parseProgrammOption(String[] args) {
        if (args.length == 0) return new HashMap<>();

        HashMap<String, String> arguments = new HashMap<>();

        for (int i = 0; i < args.length; i++) {
            if (args[i].startsWith("-") && (i + 1) < args.length) {
                arguments.put(args[i], args[i + 1]);
                i++;
            }
        }

        return arguments;
    }
}
