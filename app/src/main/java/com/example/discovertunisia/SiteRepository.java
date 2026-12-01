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
        // ---- Historique ----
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

        SITES.add(new Site("Carthage", "★ 4.6 (9k avis)",
                "Les vestiges de l'ancienne cité phénicienne puis romaine, face à la Méditerranée.",
                "historique", "Site historique", "Carthage, Tunisie",
                R.drawable.carthage, 36.8528, 10.3233));

        SITES.add(new Site("Dougga", "★ 4.7 (4k avis)",
                "Un site romain remarquablement préservé, perché sur une colline au milieu des champs.",
                "historique", "Site romain", "Téboursouk, Tunisie",
                R.drawable.dougga, 36.4233, 9.2203));

        SITES.add(new Site("Kairouan", "★ 4.6 (5k avis)",
                "Une des villes saintes de l'islam, célèbre pour sa Grande Mosquée et sa médina.",
                "historique", "Ville sainte", "Kairouan, Tunisie",
                R.drawable.kairouan, 35.6781, 10.0963));

        // ---- Naturel ----
        SITES.add(new Site("Chott el-Jérid", "★ 4.6 (3k avis)",
                "Un immense lac salé aux reflets blancs et roses, aux portes du Sahara.",
                "naturel", "Site naturel", "Tozeur, Tunisie",
                R.drawable.chottjerid, 33.7000, 8.4000));

        SITES.add(new Site("Tozeur", "★ 4.5 (4k avis)",
                "Une oasis du Sud tunisien, avec ses palmeraies et son architecture en briques.",
                "naturel", "Oasis", "Tozeur, Tunisie",
                R.drawable.tozeur, 33.9197, 8.1335));

        SITES.add(new Site("Aïn Draham", "★ 4.4 (2k avis)",
                "Une petite ville de montagne entourée de forêts de chênes-lièges, idéale pour la randonnée.",
                "naturel", "Montagne et forêt", "Jendouba, Tunisie",
                R.drawable.aindraham, 36.7797, 8.6911));

        // ---- Balnéaire ----
        SITES.add(new Site("Djerba", "★ 4.7 (6k avis)",
                "Une île aux mille charmes, avec ses plages, ses palmiers et son artisanat.",
                "balneaire", "Site balnéaire", "Djerba, Tunisie",
                R.drawable.djerba, 33.8076, 10.8451));

        SITES.add(new Site("Hammamet", "★ 4.5 (7k avis)",
                "Une station balnéaire réputée pour ses plages de sable fin et sa médina.",
                "balneaire", "Site balnéaire", "Hammamet, Tunisie",
                R.drawable.hammamet, 36.4000, 10.6167));

        SITES.add(new Site("Tabarka", "★ 4.5 (3k avis)",
                "Une ville côtière du nord-ouest, connue pour ses criques, son fort génois et la plongée.",
                "balneaire", "Site balnéaire", "Tabarka, Tunisie",
                R.drawable.tabarka, 36.9544, 8.7578));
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