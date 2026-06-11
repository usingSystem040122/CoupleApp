package com.example.prc;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new TimlineFragment())
                    .commit();
        }

        bottomNav.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                Fragment selectedFragment = null;
                int itemId = item.getItemId();

                if (itemId == R.id.nav_timeline) {
                    selectedFragment = new TimlineFragment();
                } else if (itemId == R.id.navigation_letters) {
                    selectedFragment = new LetterFragments();
                } else if (itemId == R.id.navigation_memories) {
                    selectedFragment = new MemoryFragments();
                } else if (itemId == R.id.action_logout) {
                    // =========================================================================
                    // PLACED HERE: Handles the logout navigation selection click directly
                    // =========================================================================
                    new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                            .setTitle("Logout Space 🔒")
                            .setMessage("Are you sure you want to sign out of your couple space?")
                            .setPositiveButton("Logout", new android.content.DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(android.content.DialogInterface dialog, int which) {
                                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);

                                    // Clears previous timeline activity streams from the memory track
                                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                                    startActivity(intent);
                                    finish(); // Closes MainActivity workspace fully
                                    Toast.makeText(MainActivity.this, "Signed out safely! 💕", Toast.LENGTH_SHORT).show();
                                }
                            })
                            .setNegativeButton("Cancel", null)
                            .show();

                    return false; // Returns false so the highlighted navigation state doesn't shift visually to the logout button
                }

                if (selectedFragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.fragment_container, selectedFragment)
                            .commit();
                    return true;
                }
                return false;
            }
        });
    }
}