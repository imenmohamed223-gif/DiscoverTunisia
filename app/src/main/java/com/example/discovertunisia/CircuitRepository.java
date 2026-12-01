package com.example.discovertunisia;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CircuitRepository {

    public static final int MAX_PAR_JOUR = 2;
    public static final List<Circuit> CIRCUITS = new ArrayList<>();
    private static final String PREFS = "circuits_jours_prefs";

    static {
        CIRCUITS.add(new Circuit("Circuit historique", 3, R.drawable.eljem,
                "Carthage", "Dougga", "Kairouan", "El Jem"));

        CIRCUITS.add(new Circuit("Escapade côtière", 3, R.drawable.sidibousaid,
                "Sidi Bou Saïd", "Hammamet", "Djerba"));

        CIRCUITS.add(new Circuit("Aventure dans le Sud", 2, R.drawable.tozeur,
                "Tozeur", "Chott el-Jérid"));
    }

    // Programme du circuit : une liste de noms de sites pour chaque jour
    public static List<List<String>> getJours(Context context, Circuit c) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String sauvegarde = prefs.getString(c.nom, null);
        List<List<String>> jours = new ArrayList<>();

        if (sauvegarde == null) {
            // Répartition par défaut des sites sur les jours
            for (int j = 0; j < c.jours; j++) jours.add(new ArrayList<>());
            int n = c.sites.size();
            for (int i = 0; i < n; i++) {
                int j = Math.min(c.jours - 1, (i * c.jours) / n);
                jours.get(j).add(c.sites.get(i));
            }
            return jours;
        }

        String[] parties = sauvegarde.split("##", -1);
        for (int j = 0; j < c.jours; j++) {
            List<String> jour = new ArrayList<>();
            if (j < parties.length && !parties[j].isEmpty()) {
                jour.addAll(Arrays.asList(parties[j].split(";;")));
            }
            jours.add(jour);
        }
        return jours;
    }

    // Tous les noms de sites, dans l'ordre des jours
    public static List<String> getNomsSites(Context context, Circuit c) {
        List<String> noms = new ArrayList<>();
        for (List<String> jour : getJours(context, c)) noms.addAll(jour);
        return noms;
    }

    // Les objets Site correspondants (pris dans SiteRepository)
    public static List<Site> getSites(Context context, Circuit c) {
        List<Site> resultat = new ArrayList<>();
        for (String nom : getNomsSites(context, c)) {
            for (Site s : SiteRepository.SITES) {
                if (s.nom.equals(nom)) {
                    resultat.add(s);
                    break;
                }
            }
        }
        return resultat;
    }

    public static void sauvegarderJours(Context context, Circuit c, List<List<String>> jours) {
        StringBuilder sb = new StringBuilder();
        for (int j = 0; j < jours.size(); j++) {
            if (j > 0) sb.append("##");
            sb.append(String.join(";;", jours.get(j)));
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(c.nom, sb.toString()).apply();
    }

    public static void reinitialiser(Context context, Circuit c) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().remove(c.nom).apply();
    }
}