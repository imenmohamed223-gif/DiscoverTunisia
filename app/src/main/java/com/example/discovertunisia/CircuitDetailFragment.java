package com.example.discovertunisia;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

public class CircuitDetailFragment extends Fragment {

    private static final String ARG_INDEX = "index";
    private static final int MAX = CircuitRepository.MAX_PAR_JOUR;

    private Circuit circuit;
    private LinearLayout conteneur;

    public static CircuitDetailFragment nouveau(int index) {
        CircuitDetailFragment f = new CircuitDetailFragment();
        Bundle b = new Bundle();
        b.putInt(ARG_INDEX, index);
        f.setArguments(b);
        return f;
    }

    public CircuitDetailFragment() {
        super(R.layout.fragment_circuit_detail);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int index = requireArguments().getInt(ARG_INDEX);
        circuit = CircuitRepository.CIRCUITS.get(index);

        ((TextView) view.findViewById(R.id.titreCircuit)).setText(circuit.nom);
        conteneur = view.findViewById(R.id.conteneurJours);

        view.findViewById(R.id.boutonCarte).setOnClickListener(v -> ouvrirCarte());
        view.findViewById(R.id.boutonPersonnaliser).setOnClickListener(v -> ouvrirMenu());

        afficher();
    }

    // ---------- Affichage du programme jour par jour ----------
    private void afficher() {
        conteneur.removeAllViews();
        List<List<String>> jours = CircuitRepository.getJours(requireContext(), circuit);

        for (int j = 0; j < jours.size(); j++) {
            List<String> noms = jours.get(j);

            TextView titre = new TextView(requireContext());
            titre.setText("Jour " + (j + 1) + "  •  " + noms.size() + "/" + MAX + " lieux");
            titre.setTextSize(16);
            titre.setTypeface(null, Typeface.BOLD);
            titre.setTextColor(ContextCompat.getColor(requireContext(), R.color.rouge));
            titre.setPadding(0, dp(12), 0, dp(6));
            conteneur.addView(titre);

            if (noms.isEmpty()) {
                TextView vide = new TextView(requireContext());
                vide.setText("Aucun lieu ce jour-là.");
                vide.setPadding(0, 0, 0, dp(6));
                conteneur.addView(vide);
                continue;
            }

            for (String nom : noms) {
                Site s = trouverSite(nom);
                if (s == null) continue;

                View ligne = getLayoutInflater().inflate(R.layout.item_jour_site, conteneur, false);
                ((ImageView) ligne.findViewById(R.id.imageSiteJour)).setImageResource(s.image);
                ((TextView) ligne.findViewById(R.id.nomSiteJour)).setText(s.nom);
                ((TextView) ligne.findViewById(R.id.lieuSiteJour)).setText(s.lieu);

                final int indexSite = SiteRepository.SITES.indexOf(s);
                ligne.setOnClickListener(v -> getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, SiteDetailFragment.nouveau(indexSite))
                        .addToBackStack(null)
                        .commit());

                // Appui long : retirer le lieu
                ligne.setOnLongClickListener(v -> {
                    confirmerSuppression(nom);
                    return true;
                });

                conteneur.addView(ligne);
            }
        }
    }

    private Site trouverSite(String nom) {
        for (Site s : SiteRepository.SITES) {
            if (s.nom.equals(nom)) return s;
        }
        return null;
    }

    // ---------- Menu Personnaliser ----------
    private void ouvrirMenu() {
        String[] options = {"Ajouter un lieu", "Réinitialiser le circuit"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Personnaliser")
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        choisirSite();
                    } else {
                        CircuitRepository.reinitialiser(requireContext(), circuit);
                        afficher();
                        Toast.makeText(requireContext(), "Circuit réinitialisé",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    // Étape 1 : choisir le site à ajouter (ceux qui ne sont pas déjà dans le circuit)
    private void choisirSite() {
        List<String> dejaLa = CircuitRepository.getNomsSites(requireContext(), circuit);
        List<String> disponibles = new ArrayList<>();
        for (Site s : SiteRepository.SITES) {
            if (!dejaLa.contains(s.nom)) disponibles.add(s.nom);
        }

        if (disponibles.isEmpty()) {
            Toast.makeText(requireContext(), "Tous les sites sont déjà dans ce circuit",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String[] noms = disponibles.toArray(new String[0]);
        new AlertDialog.Builder(requireContext())
                .setTitle("Quel lieu ajouter ?")
                .setItems(noms, (d, which) -> choisirJour(noms[which]))
                .setNegativeButton("Annuler", null)
                .show();
    }

    // Étape 2 : choisir le jour
    private void choisirJour(String nomSite) {
        List<List<String>> jours = CircuitRepository.getJours(requireContext(), circuit);
        String[] libelles = new String[jours.size()];
        for (int j = 0; j < jours.size(); j++) {
            int nb = jours.get(j).size();
            libelles[j] = "Jour " + (j + 1) + "  (" + nb + "/" + MAX + ")"
                    + (nb >= MAX ? " - complet" : "");
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Ajouter " + nomSite + " à quel jour ?")
                .setItems(libelles, (d, which) -> tenterAjout(nomSite, which))
                .setNegativeButton("Annuler", null)
                .show();
    }

    // Vérification : max 2 lieux par jour, sinon proposer le jour suivant (et revérifier)
    private void tenterAjout(String nomSite, int jour) {
        List<List<String>> jours = CircuitRepository.getJours(requireContext(), circuit);

        // Il reste de la place ce jour-là : on ajoute
        if (jours.get(jour).size() < MAX) {
            jours.get(jour).add(nomSite);
            CircuitRepository.sauvegarderJours(requireContext(), circuit, jours);
            afficher();
            Toast.makeText(requireContext(),
                    nomSite + " ajouté au jour " + (jour + 1), Toast.LENGTH_SHORT).show();
            return;
        }

        // Jour complet et c'est le dernier jour : plus de place
        if (jour == jours.size() - 1) {
            new AlertDialog.Builder(requireContext())
                    .setTitle("Circuit complet")
                    .setMessage("Le jour " + (jour + 1) + " est complet (" + MAX
                            + " lieux maximum) et il n'y a pas de jour suivant.\n\n"
                            + "Retirez un lieu (appui long sur sa carte) pour libérer une place.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        // Jour complet : proposer le jour suivant, qui sera vérifié à son tour
        new AlertDialog.Builder(requireContext())
                .setTitle("Jour " + (jour + 1) + " complet")
                .setMessage("Le jour " + (jour + 1) + " contient déjà " + MAX
                        + " lieux (maximum).\n\nVoulez-vous l'ajouter au jour " + (jour + 2) + " ?")
                .setPositiveButton("Oui, jour " + (jour + 2), (d, w) -> tenterAjout(nomSite, jour + 1))
                .setNegativeButton("Annuler", null)
                .show();
    }

    // ---------- Suppression d'un lieu ----------
    private void confirmerSuppression(String nomSite) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Retirer ce lieu ?")
                .setMessage(nomSite + " sera retiré du circuit.")
                .setPositiveButton("Retirer", (d, w) -> {
                    List<List<String>> jours = CircuitRepository.getJours(requireContext(), circuit);
                    for (List<String> jour : jours) jour.remove(nomSite);
                    CircuitRepository.sauvegarderJours(requireContext(), circuit, jours);
                    afficher();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    // ---------- Google Maps ----------
    private void ouvrirCarte() {
        List<Site> sites = CircuitRepository.getSites(requireContext(), circuit);
        if (sites.isEmpty()) {
            Toast.makeText(requireContext(), "Aucun site à afficher", Toast.LENGTH_SHORT).show();
            return;
        }

        Site premier = sites.get(0);
        Site dernier = sites.get(sites.size() - 1);
        StringBuilder url = new StringBuilder("https://www.google.com/maps/dir/?api=1&travelmode=driving");

        if (sites.size() == 1) {
            url.append("&destination=").append(dernier.lat).append(",").append(dernier.lng);
        } else {
            url.append("&origin=").append(premier.lat).append(",").append(premier.lng);
            url.append("&destination=").append(dernier.lat).append(",").append(dernier.lng);
            if (sites.size() > 2) {
                url.append("&waypoints=");
                for (int i = 1; i < sites.size() - 1; i++) {
                    if (i > 1) url.append("%7C");
                    url.append(sites.get(i).lat).append(",").append(sites.get(i).lng);
                }
            }
        }

        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url.toString())));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), "Impossible d'ouvrir la carte", Toast.LENGTH_SHORT).show();
        }
    }

    private int dp(int valeur) {
        return Math.round(valeur * getResources().getDisplayMetrics().density);
    }
}