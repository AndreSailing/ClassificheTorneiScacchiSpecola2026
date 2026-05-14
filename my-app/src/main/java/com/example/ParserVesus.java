package com.example;

import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class ParserVesus {

    private static final Set<String> NORME = Set.of(
        "FM","CM","IM","GM","1N","2N","3N","NC","CN","WFM","WIM"
    );

    public static Map<String, Integer> parse(File file) throws Exception {
        Map<String, Integer> risultati = new LinkedHashMap<>();

        Scanner sc = new Scanner(file);
        boolean inClassifica = false;

        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();

            if (line.startsWith("Pos.")) {
                inClassifica = true;
                sc.nextLine(); // skip ------
                continue;
            }

            if (!inClassifica || line.isEmpty()) continue;

            String[] parts = line.split("\\s+");

            // ⛔ IGNORA righe tipo "Generato da Vesus"
            if (!parts[0].matches("\\d+")) continue;

            int index = 0;

            // POSIZIONE
            int pos = Integer.parseInt(parts[index++]);

            // NUMERO GIOCATORE
            index++;

            // EVENTUALE NORMA
            while (index < parts.length && NORME.contains(parts[index])) {
                index++;
            }

            // NOME FINO A m/f
            StringBuilder nome = new StringBuilder();
            while (index < parts.length &&
                   !parts[index].equals("m") &&
                   !parts[index].equals("f")) {
                nome.append(parts[index]).append(" ");
                index++;
            }

            if (index >= parts.length) continue;

            // GENERE
            index++;

            // FEDERAZIONE
            if (index < parts.length) index++;

            // "|"
            if (index < parts.length && parts[index].equals("|")) index++;

            // Elo + Perf
            index += 2;

            // "|"
            if (index < parts.length && parts[index].equals("|")) index++;

            // SALVIAMO LA POSIZIONE (NON i punti Vesus)
            String nomeNorm = normalizzaNome(nome.toString().trim());
            risultati.put(nomeNorm, pos);
        }

        return risultati;
    }private static String normalizzaNome(String raw) {

    // minuscolo
    raw = raw.toLowerCase();

    // spazio dopo virgola
    raw = raw.replaceAll(",", ", ");

    // rimuovi spazi multipli
    raw = raw.replaceAll("\\s+", " ").trim();

    // split
    String[] parts = raw.split(" ");

    // caso: "miolato, andrea"
    if (raw.contains(",")) {
        String cognome = parts[0].replace(",", "");
        String nome = parts[1];
        return capitalize(cognome) + " " + capitalize(nome);
    }

    // caso: "miolato andrea"
    if (parts.length == 2) {
        return capitalize(parts[0]) + " " + capitalize(parts[1]);
    }

    // caso: nomi composti (es. "de bona filippo")
    StringBuilder sb = new StringBuilder();
    for (String p : parts) {
        sb.append(capitalize(p)).append(" ");
    }

    return sb.toString().trim();
}

private static String capitalize(String s) {
    if (s.isEmpty()) return s;
    return Character.toUpperCase(s.charAt(0)) + s.substring(1);
}

}
