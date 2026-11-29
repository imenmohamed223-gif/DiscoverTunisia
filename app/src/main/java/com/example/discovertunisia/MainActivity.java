package com.example.discovertunisia;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.core.view.GravityCompat;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigation;
    private GestureDetector detecteurGeste;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawerLayout);
        ActionBarDrawerToggle boutonMenu = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.menu_ouvrir, R.string.menu_fermer);
        drawerLayout.addDrawerListener(boutonMenu);
        boutonMenu.syncState();


        toolbar.setNavigationOnClickListener(v -> {
            drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
            drawerLayout.openDrawer(GravityCompat.START);
        });

        drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
            @Override
            public void onDrawerClosed(View drawerView) {
                drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            }
        });


        navigationView = findViewById(R.id.navigationView);
        navigationView.setNavigationItemSelectedListener(element -> {
            ouvrirElement(element.getItemId());
            drawerLayout.closeDrawers();
            return true;
        });



        bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnItemSelectedListener(element -> {
            ouvrirElement(element.getItemId());
            return true;
        });

        if (savedInstanceState == null) {
            ouvrirElement(R.id.nav_accueil);
        }
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                } else if (bottomNavigation.getSelectedItemId() != R.id.nav_accueil) {
                    bottomNavigation.setSelectedItemId(R.id.nav_accueil);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

        detecteurGeste = new GestureDetector(this, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onFling(MotionEvent debut, MotionEvent fin, float vx, float vy) {
                if (debut == null) return false;
                float largeurEcran = getResources().getDisplayMetrics().widthPixels;
                float dx = fin.getX() - debut.getX();
                float dy = fin.getY() - debut.getY();
                if (debut.getX() < largeurEcran * 0.2f && dx > 200 && Math.abs(dx) > Math.abs(dy)) {
                    getOnBackPressedDispatcher().onBackPressed();
                    return true;
                }
                return false;
            }
        });
    }
    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        detecteurGeste.onTouchEvent(ev);
        return super.dispatchTouchEvent(ev);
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
        } else if (id == R.id.nav_deconnexion) {
            Toast.makeText(this, "Déconnexion", Toast.LENGTH_SHORT).show();
            return;
        }

        navigationView.setCheckedItem(id);
        MenuItem item = bottomNavigation.getMenu().findItem(id);
        if (item != null) item.setChecked(true);
    }

    private void afficherFragment(Fragment fragment, String titre) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(titre);
        }
    }
}
