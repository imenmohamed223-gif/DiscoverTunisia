package com.example.discovertunisia;

import java.util.ArrayList;
import java.util.List;

public class SiteRepository {

    public static final List<Site> SITES = new ArrayList<>();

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




        SITES.add(new Site("Carthage", "★ 4.7 (9k avis)",
                "Ancienne capitale punique et romaine, avec ses thermes d'Antonin et sa vue sur le golfe de Tunis.",
                "historique", "Site archéologique", "Carthage, Tunisie",
                R.drawable.carthage, 36.8528, 10.3233));

        SITES.add(new Site("Dougga", "★ 4.8 (5k avis)",
                "La ville romaine la mieux conservée d'Afrique du Nord, classée au patrimoine mondial de l'UNESCO.",
                "historique", "Site archéologique", "Téboursouk, Tunisie",
                R.drawable.dougga, 36.4236, 9.2197));

        SITES.add(new Site("Kairouan", "★ 4.7 (7k avis)",
                "Ville sainte célèbre pour sa Grande Mosquée, sa médina et ses fameux makrouds.",
                "historique", "Ville historique", "Kairouan, Tunisie",
                R.drawable.kairouan, 35.6812, 10.1036));


        SITES.add(new Site("Hammamet", "★ 4.6 (11k avis)",
                "Station balnéaire réputée pour ses plages de sable fin, sa médina et ses jardins de jasmin.",
                "balneaire", "Site balnéaire", "Hammamet, Tunisie",
                R.drawable.hammamet, 36.4000, 10.6167));

        SITES.add(new Site("Tabarka", "★ 4.6 (4k avis)",
                "Entre mer et forêts, connue pour ses aiguilles rocheuses, son fort génois et la plongée sous-marine.",
                "balneaire", "Site balnéaire", "Tabarka, Tunisie",
                R.drawable.tabarka, 36.9544, 8.7580));


        SITES.add(new Site("Tozeur", "★ 4.7 (6k avis)",
                "Porte du désert, célèbre pour son oasis de palmiers, ses briques ocres et ses paysages de cinéma.",
                "naturel", "Oasis", "Tozeur, Tunisie",
                R.drawable.tozeur, 33.9197, 8.1335));

        SITES.add(new Site("Chott el Jérid", "★ 4.6 (3k avis)",
                "Le plus grand lac salé du Sahara, avec ses mirages et ses couleurs magiques au lever du soleil.",
                "naturel", "Lac salé", "Kébili, Tunisie",
                R.drawable.chottjerid, 33.7000, 8.4000));

        SITES.add(new Site("Aïn Draham", "★ 4.5 (2k avis)",
                "Village de montagne entouré de forêts de chênes-lièges, idéal pour la randonnée et la fraîcheur.",
                "naturel", "Montagne", "Aïn Draham, Tunisie",
                R.drawable.aindraham, 36.7833, 8.6833));
    }
}