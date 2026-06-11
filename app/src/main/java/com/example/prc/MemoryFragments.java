package com.example.prc;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MemoryFragments extends Fragment {

    private RecyclerView rvMemoryGrid;
    private DatabaseHelper dbHelper;
    private MemoryGridAdapter adapter;

    private ArrayList<String> imagePaths = new ArrayList<>();
    private ArrayList<String> captions = new ArrayList<>();
    private ArrayList<String> dates = new ArrayList<>();

    public MemoryFragments() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_memory_fragments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        rvMemoryGrid = view.findViewById(R.id.rv_memory_grid);

        // Set up layout as a 2-column grid instead of a list line
        rvMemoryGrid.setLayoutManager(new GridLayoutManager(requireContext(), 2));

        // =========================================================================
        // ADDED HERE: Fixes the scrolling lock behavior on the Scrapbook Grid screen
        // =========================================================================
        rvMemoryGrid.setNestedScrollingEnabled(true);

        adapter = new MemoryGridAdapter(requireContext(), imagePaths, captions, dates);
        rvMemoryGrid.setAdapter(adapter);

        loadAlbumPhotos();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAlbumPhotos(); // Auto-refresh grid when a user posts a new moment on the timeline
    }

    private void loadAlbumPhotos() {
        imagePaths.clear();
        captions.clear();
        dates.clear();

        // Querying the existing moments data table records safely
        Cursor cursor = dbHelper.getAllMoments();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int imgIdx = cursor.getColumnIndex("image_path");
                int capIdx = cursor.getColumnIndex("caption");
                int dateIdx = cursor.getColumnIndex("date");

                if (imgIdx >= 0 && capIdx >= 0 && dateIdx >= 0) {
                    imagePaths.add(cursor.getString(imgIdx));
                    captions.add(cursor.getString(capIdx));
                    dates.add(cursor.getString(dateIdx));
                }
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
    }
}