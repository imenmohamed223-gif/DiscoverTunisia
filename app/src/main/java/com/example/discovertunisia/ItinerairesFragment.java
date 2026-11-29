package com.example.discovertunisia;

import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.text.Normalizer;

public class ItinerairesFragment extends Fragment {

    private static final String[] WILAYAS = {
            "Ariana", "Béja", "Ben Arous", "Bizerte", "Gabès", "Gafsa",
            "Jendouba", "Kairouan", "Kasserine", "Kébili", "Le Kef", "Mahdia",
            "La Manouba", "Médenine", "Monastir", "Nabeul", "Sfax", "Sidi Bouzid",
            "Siliana", "Sousse", "Tataouine", "Tozeur", "Tunis", "Zaghouan"
    };

    private LinearLayout listeItineraires;
    private TextView compte, texteVide;

    public ItinerairesFragment() {
        super(R.layout.fragment_itineraires);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        listeItineraires = view.findViewById(R.id.listeItineraires);
        compte = view.findViewById(R.id.compteItineraires);
        texteVide = view.findViewById(R.id.texteVideItineraires);

        ajouterItineraire("Escapade à Sidi Bou Saïd", "Tunis", "2 jours • 5 lieux", R.drawable.sidibousaid);
        ajouterItineraire("Circuit historique", "Mahdia", "1 jour • 3 lieux", R.drawable.eljem);

        view.findViewById(R.id.boutonNouvelItineraire)
                .setOnClickListener(v -> ouvrirDialogue());
    }

    private void ouvrirDialogue() {
        LinearLayout boite = new LinearLayout(requireContext());
        boite.setOrientation(LinearLayout.VERTICAL);
        int marge = (int) (20 * getResources().getDisplayMetrics().density);
        boite.setPadding(marge, marge / 2, marge, 0);

        EditText champNom = new EditText(requireContext());
        champNom.setHint("Nom de l'itinéraire");
        champNom.setInputType(InputType.TYPE_CLASS_TEXT);
        boite.addView(champNom);

        Spinner choixWilaya = new Spinner(requireContext());
        choixWilaya.setAdapter(new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_dropdown_item, WILAYAS));
        boite.addView(choixWilaya);

        new AlertDialog.Builder(requireContext())
                .setTitle("Nouvel itinéraire")
                .setView(boite)
                .setPositiveButton("Ajouter", (dialogue, which) -> {
                    String nom = champNom.getText().toString().trim();
                    String wilaya = (String) choixWilaya.getSelectedItem();
                    if (nom.isEmpty()) {
                        Toast.makeText(requireContext(), "Écrire un nom", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    ajouterItineraire(nom, wilaya, "1 jour", imageWilaya(wilaya));
                })
                .setNegativeButton("Annuler", null)
                .show();
    }

    private int imageWilaya(String wilaya) {
        switch (normaliser(wilaya)) {
            case "tunis":    return R.drawable.medina;
            case "mahdia":   return R.drawable.eljem;
            case "medenine": return R.drawable.djerba;
            // case "gafsa": return R.drawable.gafsa;
        }

        for (Site s : SiteRepository.SITES) {
            if (normaliser(s.lieu).contains(normaliser(wilaya))) {
                return s.image;
            }
        }
        return R.drawable.tunisie;
    }

    private String normaliser(String texte) {
        return Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }

    private void ajouterItineraire(String titre, String wilaya, String detail, int image) {
        View carte = LayoutInflater.from(requireContext())
                .inflate(R.layout.item_itineraire, listeItineraires, false);

        ((TextView) carte.findViewById(R.id.titreItineraire)).setText(titre);
        ((TextView) carte.findViewById(R.id.lieuItineraire)).setText("📍 " + wilaya);
        ((TextView) carte.findViewById(R.id.detailItineraire)).setText(detail);
        ((ImageView) carte.findViewById(R.id.imageItineraire)).setImageResource(image);

        carte.setOnClickListener(v ->
                Toast.makeText(requireContext(), titre, Toast.LENGTH_SHORT).show());

        carte.findViewById(R.id.boutonSupprimer).setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Supprimer cet itinéraire ?")
                        .setMessage(titre)
                        .setPositiveButton("Supprimer", (d, w) -> {
                            listeItineraires.removeView(carte);
                            mettreAJourCompte();
                        })
                        .setNegativeButton("Annuler", null)
                        .show());

        listeItineraires.addView(carte);
        mettreAJourCompte();
    }

    private void mettreAJourCompte() {
        int n = listeItineraires.getChildCount();
        compte.setText(n + (n > 1 ? " itinéraires" : " itinéraire"));
        texteVide.setVisibility(n == 0 ? View.VISIBLE : View.GONE);
    }
}