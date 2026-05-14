package com.example;

import java.util.ArrayList;
import java.util.List;

public class Giocatore {
    private final int TORNEI_CONSIDERATI = 8;
    private String nome;
    private List<Integer> punteggi = new ArrayList<>();

    public Giocatore(String nome) {
        this.nome = nome.trim();
    }

    public void addPunteggio(int p) {
        punteggi.add(p);
    }

    public String getNome() {
        return nome;
    }

    public int getTorneiGiocati() {
        return punteggi.size();
    }

    public int punteggioTotale() {
        List<Integer> copy = new ArrayList<>(punteggi);

        while (copy.size() > TORNEI_CONSIDERATI) {
            copy.remove(copy.indexOf(java.util.Collections.min(copy)));
        }

        return copy.stream().mapToInt(Integer::intValue).sum();
    }
}
