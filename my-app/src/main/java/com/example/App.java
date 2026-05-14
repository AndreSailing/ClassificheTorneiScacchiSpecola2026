package com.example;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

public class App {

    // Tabella dei punti assegnati in base alla posizione (1° → 50, 2° → 44, ecc.)
    static final Integer[] PUNTEGGI = {
        50,44,41,38,35,32,30,28,26,24,
        22,20,18,16,14,12,10,9,8,7,
        6,5,4,3,2
    };

    // Restituisce i punti circuito in base alla posizione
    public static int punteggioDaPosizione(int pos) {
        if (pos >= 1 && pos <= PUNTEGGI.length)
            return PUNTEGGI[pos - 1];  // pos-1 perché l’array parte da 0
        return 1; // dal 26° posto in poi assegna 1 punto
    }

    public static void main(String[] args) throws Exception {

        Scanner input = new Scanner(System.in);

        // Chiede all’utente la cartella che contiene i file STANDING Vesus
        System.out.println("Inserisci il percorso della cartella con i file TXT Vesus:");
        File folder = new File(input.nextLine());
        input.close();

        // Controlla che la cartella esista ed è una directory
        if (!folder.exists() || !folder.isDirectory()) {
            System.err.println("Cartella non valida.");
            return;
        }

        // Gson serve per salvare e caricare i dati dei giocatori da un file JSON
        Gson gson = new Gson();
        File json = new File("Giocatori.json");

        // Se esiste un JSON precedente, lo carica. Altrimenti crea una lista vuota.
        List<Giocatore> giocatori = json.exists()
            ? gson.fromJson(new FileReader(json), new TypeToken<List<Giocatore>>(){}.getType())
            : new ArrayList<>();

        // Mappa nome → oggetto Giocatore (per aggiornare i punteggi)
        Map<String, Giocatore> map = new HashMap<>();
        for (Giocatore g : giocatori) map.put(g.getNome(), g);

        // Filtra solo i file .txt nella cartella
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"));

        if (files == null || files.length == 0) {
            System.err.println("Nessun file TXT trovato.");
            return;
        }

        System.out.println("Trovati " + files.length + " file. Elaborazione...");

        // Ciclo su tutti i file STANDING trovati
        for (File f : files) {
            System.out.println("→ Leggo: " + f.getName());

            // ParserVesus.parse() restituisce una mappa: Nome → Posizione
            Map<String, Integer> risultati = ParserVesus.parse(f);

            // Per ogni giocatore trovato nel file
            for (Map.Entry<String, Integer> e : risultati.entrySet()) {
                String nome = e.getKey();
                int posizione = e.getValue();   // posizione reale in classifica
                int punti = punteggioDaPosizione(posizione); // punti circuito

                // Se il giocatore non esiste ancora, lo crea
                map.putIfAbsent(nome, new Giocatore(nome));

                // Aggiunge i punti del torneo corrente
                map.get(nome).addPunteggio(punti);
            }
        }

        // Converte la mappa in lista per ordinarla
        List<Giocatore> lista = new ArrayList<>(map.values());

        // Ordina per punteggio totale decrescente, poi per nome
        lista.sort(
            Comparator.comparing(Giocatore::punteggioTotale).reversed()
                      .thenComparing(Giocatore::getNome)
        );

        // Scrive la classifica finale in un file TXT
        FileWriter out = new FileWriter("ClassificaFinale.txt");
        int rank = 1;        // posizione reale nella classifica
        int lastScore = -1;  // punteggio precedente (per gestire ex aequo)
        int printedRank = 1; // posizione stampata (gestisce i pari merito)

        for (Giocatore g : lista) {
            int score = g.punteggioTotale();

            // Se il punteggio cambia, aggiorna la posizione stampata
            if (score != lastScore) {
                printedRank = rank;
                lastScore = score;
            }

            // Scrive una riga: "1 - Nome - 120"
            out.write(printedRank + " - " + g.getNome() + " - " + score + "\n");
            rank++;
        }

        out.close();
        System.out.println("Classifica finale salvata in ClassificaFinale.txt");

        // Aggiorna anche il file JSON con i punteggi aggiornati
        FileWriter fw = new FileWriter(json);
        gson.toJson(lista, fw);
        fw.close();
    }
}
