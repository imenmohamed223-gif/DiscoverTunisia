package com.example.discovertunisia;

import java.util.Arrays;
import java.util.List;

public class Circuit {
    public String nom;
    public int jours;
    public int image;
    public List<String> sites;

    public Circuit(String nom, int jours, int image, String... sites) {
        this.nom = nom;
        this.jours = jours;
        this.image = image;
        this.sites = Arrays.asList(sites);
    }
}
