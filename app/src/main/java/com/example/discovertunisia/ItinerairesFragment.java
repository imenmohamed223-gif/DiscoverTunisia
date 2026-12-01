package com.example.discovertunisia;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ItinerairesFragment extends Fragment {

    public ItinerairesFragment() {
        super(R.layout.fragment_itineraires);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        LinearLayout liste = view.findViewById(R.id.listeCircuits);

        for (int i = 0; i < CircuitRepository.CIRCUITS.size(); i++) {
            final int index = i;
            Circuit c = CircuitRepository.CIRCUITS.get(i);
            int nb = CircuitRepository.getNomsSites(requireContext(), c).size();

            View carte = getLayoutInflater().inflate(R.layout.item_circuit, liste, false);
            ((ImageView) carte.findViewById(R.id.imageCircuit)).setImageResource(c.image);
            ((TextView) carte.findViewById(R.id.nomCircuit)).setText(c.nom);
            ((TextView) carte.findViewById(R.id.detailCircuit)).setText(
                    c.jours + (c.jours > 1 ? " jours" : " jour") + " • "
                            + nb + (nb > 1 ? " lieux" : " lieu"));

            carte.setOnClickListener(v -> getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, CircuitDetailFragment.nouveau(index))
                    .addToBackStack(null)
                    .commit());

            liste.addView(carte);
        }
    }
}