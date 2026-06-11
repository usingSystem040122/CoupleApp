package com.example.prc;

import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class LetterFragments extends Fragment {

    private EditText etLetterContent;
    private Button btnSaveLetter;
    private RecyclerView rvLetters;
    private DatabaseHelper dbHelper;
    private LetterAdapter adapter;

    private ArrayList<String> letterList = new ArrayList<>();
    private ArrayList<String> dateList = new ArrayList<>();
    private ArrayList<Integer> idList = new ArrayList<>();

    public LetterFragments() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_letter_fragments, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());

        etLetterContent = view.findViewById(R.id.et_letter_content);
        btnSaveLetter = view.findViewById(R.id.btn_save_letter);
        rvLetters = view.findViewById(R.id.rv_letters);

        rvLetters.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter = new LetterAdapter(letterList, dateList, idList);
        rvLetters.setAdapter(adapter);

        loadLettersFromDatabase();

        btnSaveLetter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String message = etLetterContent.getText().toString().trim();
                String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

                if (message.isEmpty()) {
                    Toast.makeText(requireContext(), "Your note cannot be empty!", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean saved = dbHelper.addLetter(message, currentDate);
                if (saved) {
                    etLetterContent.setText("");
                    loadLettersFromDatabase();
                    Toast.makeText(requireContext(), "Letter sent! 💕", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(requireContext(), "Failed to save message", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    // =========================================================================
    // ADDED: Lifecycle method to automatically pull fresh edits from SQLite
    // whenever a user exits the LetterDetailActivity via the back button
    // =========================================================================
    @Override
    public void onResume() {
        super.onResume();
        loadLettersFromDatabase();
    }

    private void loadLettersFromDatabase() {
        letterList.clear();
        dateList.clear();
        idList.clear();

        Cursor cursor = dbHelper.getAllLetters();
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int idIndex = cursor.getColumnIndex("id");
                int textIndex = cursor.getColumnIndex("message");
                int dateIndex = cursor.getColumnIndex("date");

                if (idIndex >= 0 && textIndex >= 0 && dateIndex >= 0) {
                    idList.add(cursor.getInt(idIndex));
                    letterList.add(cursor.getString(textIndex));
                    dateList.add(cursor.getString(dateIndex));
                }
            }
            cursor.close();
        }
        adapter.notifyDataSetChanged();
    }
}