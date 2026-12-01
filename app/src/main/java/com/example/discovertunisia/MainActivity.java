package com.example.discovertunisia;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Recharger les favoris sauvegardés
        SiteRepository.chargerFavoris(this);

        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        NavigationView navigationView = findViewById(R.id.navigationView);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        // Toolbar + bouton hamburger
        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.app_name, R.string.app_name);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Menu latéral
        navigationView.setNavigationItemSelectedListener(element -> {
            ouvrirElement(element.getItemId());
            drawerLayout.closeDrawers();
            return true;
        });

        // Barre du bas
        bottomNavigation.setOnItemSelectedListener(element -> {
            ouvrirElement(element.getItemId());
            return true;
        });

        // Écran de démarrage
        if (savedInstanceState == null) {
            ouvrirElement(R.id.nav_accueil);
        }
    }

    private void ouvrirElement(int id) {
        if (id == R.id.nav_accueil) {
            afficherFragment(new HomeFragment(), "Discover Tunisia");
        } else if (id == R.id.nav_sites) {
            afficherFragment(new SitesFragment(), "Sites touristiques");
        } else if (id == R.id.nav_itineraires) {
            afficherFragment(new ItinerairesFragment(), "Itinéraires");
        } else if (id == R.id.nav_favoris) {
            afficherFragment(new FavorisFragment(), "Favoris");
        } else if (id == R.id.nav_apropos) {
            afficherFragment(new AboutFragment(), "À propos");
        } else if (id == R.id.nav_parametres) {
            Toast.makeText(this, "Paramètres", Toast.LENGTH_SHORT).show();
            return;
        } else {
            return;
        }

        // Garder la barre du bas synchronisée
        if (bottomNavigation.getMenu().findItem(id) != null) {
            bottomNavigation.getMenu().findItem(id).setChecked(true);
        }
    }

    private void afficherFragment(Fragment fragment, String titre) {
        toolbar.setTitle(titre);
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawers();
        } else {
            super.onBackPressed();
        }
    }
}
