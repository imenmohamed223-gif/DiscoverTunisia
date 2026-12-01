package com.example.discovertunisia;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SiteRepository {

    public static final List<Site> SITES = new ArrayList<>();

    private static final String PREFS = "favoris_prefs";
    private static final String CLE = "favoris";

    static {
        SITES.add(new Site("El Jem", "★ 4.8 (12k avis)",
                "L'amphithéâtre d'El Jem est l'un des plus grands amphithéâtres romains au monde, un site historique à ne pas manquer en Tunisie.",
                "historique", "Site historique", "El Jem, Tunisie",
                R.drawable.eljem, 35.2964, 10.7068));

        SITES.add(new Site("Sidi Bou Saïd", "★ 4.7 (8k avis)",
                "Un village pittoresque aux couleurs bleues et blanches, perché au-dessus de la mer.",
                "historique", "Village pittoresque", "Sidi Bou Saïd, Tunisie",
                R.drawable.sidibousaid, 36.8700, 10.3411));

        SITES.add(new Site("La Médina de Tunis", "★ 4.6 (10k avis)",
                "Un voyage au cœur de l'histoire, entre souks, ruelles et monuments anciens.",
                "historique", "Site historique", "Tunis, Tunisie",
                R.drawable.medina, 36.7981, 10.1708));

        SITES.add(new Site("Djerba", "★ 4.7 (6k avis)",
                "Une île aux mille charmes, avec ses plages, ses palmiers et son artisanat.",
                "balneaire", "Site balnéaire", "Djerba, Tunisie",
                R.drawable.djerba, 33.8076, 10.8451));

        // ---- Sites naturels (image temporaire : à remplacer) ----
        SITES.add(new Site("Chott el-Jérid", "★ 4.6 (3k avis)",
                "Un immense lac salé aux reflets blancs et roses, aux portes du Sahara.",
                "naturel", "Site naturel", "Tozeur, Tunisie",
                R.drawable.medina, 33.7000, 8.4000));

        SITES.add(new Site("Douz et le Sahara", "★ 4.7 (5k avis)",
                "La porte du désert : dunes dorées, balades à dos de dromadaire et nuits sous les étoiles.",
                "naturel", "Site naturel", "Douz, Tunisie",
                R.drawable.medina, 33.4500, 9.0200));

        SITES.add(new Site("Parc national d'Ichkeul", "★ 4.5 (2k avis)",
                "Un lac et des zones humides où des milliers d'oiseaux migrateurs viennent passer l'hiver.",
                "naturel", "Parc national", "Bizerte, Tunisie",
                R.drawable.medina, 37.1500, 9.6667));
    }

    // Recharge l'état des favoris depuis la mémoire du téléphone
    public static void chargerFavoris(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        Set<String> noms = prefs.getStringSet(CLE, new HashSet<>());
        for (Site s : SITES) {
            s.favori = noms.contains(s.nom);
        }
    }

    // Ajoute ou retire un site des favoris, puis sauvegarde
    public static void basculerFavori(Context context, Site site) {
        site.favori = !site.favori;

        Set<String> noms = new HashSet<>();
        for (Site s : SITES) {
            if (s.favori) noms.add(s.nom);
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putStringSet(CLE, noms)
                .apply();
    }

    // Liste des sites favoris
    public static List<Site> getFavoris() {
        List<Site> resultat = new ArrayList<>();
        for (Site s : SITES) {
            if (s.favori) resultat.add(s);
        }
        return resultat;
    }
}