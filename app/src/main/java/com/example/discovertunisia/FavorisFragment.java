package com.example.discovertunisia;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class FavorisFragment extends Fragment {

    private LinearLayout liste;
    private TextView texteVide;

    public FavorisFragment() {
        super(R.layout.fragment_favoris);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        liste = view.findViewById(R.id.listeFavoris);
        texteVide = view.findViewById(R.id.texteVide);
        afficher();
    }

    private void afficher() {
        liste.removeAllViews();

        for (Site s : SiteRepository.SITES) {
            if (!s.favori) continue;

            View carte = getLayoutInflater().inflate(R.layout.item_favori, liste, false);
            ((ImageView) carte.findViewById(R.id.imageFavori)).setImageResource(s.image);
            ((TextView) carte.findViewById(R.id.nomFavori)).setText(s.nom);

            carte.findViewById(R.id.coeurFavori).setOnClickListener(v -> {
                SiteRepository.basculerFavori(requireContext(), s);
                Toast.makeText(requireContext(), s.nom + " retiré des favoris",
                        Toast.LENGTH_SHORT).show();
                afficher();
            });

            carte.setOnClickListener(v -> {
                int index = SiteRepository.SITES.indexOf(s);
                getParentFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, SiteDetailFragment.nouveau(index))
                        .addToBackStack(null)
                        .commit();
            });

            liste.addView(carte);
        }

        texteVide.setVisibility(liste.getChildCount() == 0 ? View.VISIBLE : View.GONE);
    }
}