package com.example.prc;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class TimlineFragment extends Fragment {

    private TextView tvDayCounter, tvPickDateClick;
    private LinearLayout layoutCounterView, layoutDateSetup;
    private Button btnSaveAnniversary;

    private RecyclerView rvTimeline;
    private FloatingActionButton fabAdd;
    private DatabaseHelper dbHelper;
    private MomentAdapter adapter;

    private ArrayList<String> imagePaths = new ArrayList<>();
    private ArrayList<String> captions = new ArrayList<>();
    private ArrayList<String> dates = new ArrayList<>();

    private SharedPreferences sharedPreferences;
    private String selectedDateStr = "";

    public TimlineFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_timline, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        sharedPreferences = requireContext().getSharedPreferences("CoupleAppPrefs", Context.MODE_PRIVATE);

        // Bind layout views
        tvDayCounter = view.findViewById(R.id.tv_day_counter);
        tvPickDateClick = view.findViewById(R.id.tv_pick_date_click);
        layoutCounterView = view.findViewById(R.id.layout_counter_view);
        layoutDateSetup = view.findViewById(R.id.layout_date_setup);
        btnSaveAnniversary = view.findViewById(R.id.btn_save_anniversary);
        rvTimeline = view.findViewById(R.id.rv_timeline);
        fabAdd = view.findViewById(R.id.fab_add_moment);

        rvTimeline.setLayoutManager(new LinearLayoutManager(requireContext()));

        // =========================================================================
        // ADDED HERE: Fixes the scrolling lock behavior on the Timeline screen
        // =========================================================================
        rvTimeline.setNestedScrollingEnabled(true);

        adapter = new MomentAdapter(imagePaths, captions, dates);
        rvTimeline.setAdapter(adapter);

        // Check if an anniversary date is already saved on the phone
        checkAnniversarySetup();
        loadMoments();

        // =========================================================================
        // ADDED: LONG-CLICK TRIGGER TO RESET ACCIDENTAL DATES
        // =========================================================================
        tvDayCounter.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                // Remove the stored preference key completely
                sharedPreferences.edit().remove("anniversary_date").apply();

                // Reset selected string variable reference
                selectedDateStr = "";
                tvPickDateClick.setText("Click to Select Date");

                // Toggle visibility frames instantly back to selection mode
                checkAnniversarySetup();

                Toast.makeText(requireContext(), "Resetting anniversary date... 💕", Toast.LENGTH_SHORT).show();
                return true; // Returns true to signify the click event was handled completely
            }
        });

        // Open calendar popup when clicking the input text view
        tvPickDateClick.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        // Save selected date to SharedPreferences
        btnSaveAnniversary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedDateStr.isEmpty()) {
                    Toast.makeText(requireContext(), "Please pick a date first!", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Persist the string safely to local device preferences storage
                sharedPreferences.edit().putString("anniversary_date", selectedDateStr).apply();
                Toast.makeText(requireContext(), "Anniversary Saved! ❤️", Toast.LENGTH_SHORT).show();

                checkAnniversarySetup(); // Switch views instantly to counter mode
            }
        });

        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getActivity(), AddMomentActivity.class);
                startActivityForResult(intent, 201);
            }
        });
    }

    private void checkAnniversarySetup() {
        String savedDate = sharedPreferences.getString("anniversary_date", null);

        if (savedDate == null) {
            layoutCounterView.setVisibility(View.GONE);
            layoutDateSetup.setVisibility(View.VISIBLE);
        } else {
            layoutDateSetup.setVisibility(View.GONE);
            layoutCounterView.setVisibility(View.VISIBLE);
            updateDayCounter(savedDate);
        }
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        selectedDateStr = String.format(Locale.getDefault(), "%02d/%02d/%d", dayOfMonth, (month + 1), year);
                        tvPickDateClick.setText(selectedDateStr);
                    }
                }, year, month, day);
        datePickerDialog.show();
    }

    private void updateDayCounter(String anniversaryDateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        try {
            Date anniversaryDate = sdf.parse(anniversaryDateStr);
            Date currentDate = new Date();

            if (anniversaryDate != null) {
                long diffInMillies = currentDate.getTime() - anniversaryDate.getTime();
                long diffInDays = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS);

                long displayedDays = diffInDays + 1;

                if (displayedDays < 1) {
                    tvDayCounter.setText("1 Day");
                } else {
                    tvDayCounter.setText(displayedDays + " Days");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            tvDayCounter.setText("Error");
        }
    }

    private void loadMoments() {
        imagePaths.clear();
        captions.clear();
        dates.clear();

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

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 201 && resultCode == Activity.RESULT_OK) {
            loadMoments();
        }
    }
}