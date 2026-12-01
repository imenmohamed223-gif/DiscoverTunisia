package com.example.discovertunisia;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CircuitRepository {

    public static final List<Circuit> CIRCUITS = new ArrayList<>();
    private static final String PREFS = "circuits_prefs";

    static {
        CIRCUITS.add(new Circuit("Circuit historique", 3, R.drawable.eljem,
                "Carthage", "Dougga", "Kairouan", "El Jem"));

        CIRCUITS.add(new Circuit("Escapade côtière", 3, R.drawable.sidibousaid,
                "Sidi Bou Saïd", "Hammamet", "Djerba"));

        CIRCUITS.add(new Circuit("Aventure dans le Sud", 2, R.drawable.tozeur,
                "Tozeur", "Chott el-Jérid"));
    }

    // Noms des sites du circuit (version personnalisée si elle existe)
    public static List<String> getNomsSites(Context context, Circuit c) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String sauvegarde = prefs.getString(c.nom, null);
        if (sauvegarde == null) return new ArrayList<>(c.sites);

        List<String> noms = new ArrayList<>();
        if (!sauvegarde.isEmpty()) noms.addAll(Arrays.asList(sauvegarde.split(";;")));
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

    public static void sauvegarder(Context context, Circuit c, List<String> noms) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(c.nom, TextUtils.join(";;", noms)).apply();
    }

    public static void reinitialiser(Context context, Circuit c) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().remove(c.nom).apply();
    }
}
