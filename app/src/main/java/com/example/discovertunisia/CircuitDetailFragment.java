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
import java.util.Arrays;
import java.util.List;

public class CircuitDetailFragment extends Fragment {

    private static final String ARG_INDEX = "index";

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
        view.findViewById(R.id.boutonPersonnaliser).setOnClickListener(v -> ouvrirDialogue());

        afficher();
    }

    // Affiche le programme jour par jour
    private void afficher() {
        conteneur.removeAllViews();
        List<Site> sites = CircuitRepository.getSites(requireContext(), circuit);
        int n = sites.size();
        int jourPrecedent = 0;

        for (int i = 0; i < n; i++) {
            Site s = sites.get(i);
            int jour = Math.min(circuit.jours, (i * circuit.jours) / n + 1);

            if (jour != jourPrecedent) {
                TextView titre = new TextView(requireContext());
                titre.setText("Jour " + jour);
                titre.setTextSize(16);
                titre.setTypeface(null, Typeface.BOLD);
                titre.setTextColor(ContextCompat.getColor(requireContext(), R.color.rouge));
                titre.setPadding(0, dp(12), 0, dp(6));
                conteneur.addView(titre);
                jourPrecedent = jour;
            }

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

            conteneur.addView(ligne);
        }

        if (n == 0) {
            TextView vide = new TextView(requireContext());
            vide.setText("Aucun site dans ce circuit.");
            vide.setPadding(0, dp(12), 0, dp(12));
            conteneur.addView(vide);
        }
    }

    // Ouvre Google Maps avec le trajet entre les sites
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

    // Boîte de dialogue : cocher / décocher les sites du circuit
    private void ouvrirDialogue() {
        int total = SiteRepository.SITES.size();
        String[] noms = new String[total];
        boolean[] coches = new boolean[total];
        List<String> actuels = CircuitRepository.getNomsSites(requireContext(), circuit);

        for (int i = 0; i < total; i++) {
            noms[i] = SiteRepository.SITES.get(i).nom;
            coches[i] = actuels.contains(noms[i]);
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Personnaliser")
                .setMultiChoiceItems(noms, coches, (d, which, estCoche) -> coches[which] = estCoche)
                .setPositiveButton("Enregistrer", (d, w) -> {
                    List<String> nouveaux = new ArrayList<>();
                    // On garde d'abord l'ordre existant du circuit
                    for (String n : actuels) {
                        int i = Arrays.asList(noms).indexOf(n);
                        if (i >= 0 && coches[i]) nouveaux.add(n);
                    }
                    // Puis on ajoute les nouveaux sites cochés
                    for (int i = 0; i < total; i++) {
                        if (coches[i] && !nouveaux.contains(noms[i])) nouveaux.add(noms[i]);
                    }

                    if (nouveaux.isEmpty()) {
                        Toast.makeText(requireContext(), "Choisissez au moins un site",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        CircuitRepository.sauvegarder(requireContext(), circuit, nouveaux);
                        afficher();
                    }
                })
                .setNeutralButton("Réinitialiser", (d, w) -> {
                    CircuitRepository.reinitialiser(requireContext(), circuit);
                    afficher();
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private int dp(int valeur) {
        return Math.round(valeur * getResources().getDisplayMetrics().density);
    }
}