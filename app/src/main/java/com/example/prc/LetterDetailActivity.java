package com.example.prc;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class LetterDetailActivity extends AppCompatActivity {

    private TextView tvMessage;
    private DatabaseHelper dbHelper;
    private int letterId;
    private String messageBody;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_letter_detail);

        dbHelper = new DatabaseHelper(this);

        TextView tvDate = findViewById(R.id.tv_detail_letter_date);
        tvMessage = findViewById(R.id.tv_detail_letter_text);
        FloatingActionButton fabEdit = findViewById(R.id.fab_edit_letter);

        // 1. Bind your new return floating action button here
        FloatingActionButton fabBack = findViewById(R.id.fab_back_letter);

        // Capture incoming intent payloads
        letterId = getIntent().getIntExtra("letter_id", -1);
        messageBody = getIntent().getStringExtra("full_message");
        String date = getIntent().getStringExtra("message_date");

        tvDate.setText("Sent on: " + date);
        tvMessage.setText(messageBody);

        // 2. ADDED: Click functionality to close the screen and return
        fabBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish(); // This terminates this activity and takes them back to the list layout!
            }
        });

        // Pencil Button Click Action Listener
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog();
            }
        });
    }

    private void showEditDialog() {
        // Create an input text widget container dynamically inside our popup layout
        final EditText etInput = new EditText(this);
        etInput.setText(messageBody); // Pre-fill with old data text content automatically
        etInput.setPadding(40, 40, 40, 40);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Edit Your Note ✍️")
                .setView(etInput)
                .setPositiveButton("Save Changes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String updatedText = etInput.getText().toString().trim();

                        if (updatedText.isEmpty()) {
                            Toast.makeText(LetterDetailActivity.this, "Note cannot be empty!", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        // Execute update query against local SQLite store using row ID reference match
                        boolean isUpdated = dbHelper.updateLetter(letterId, updatedText);
                        if (isUpdated) {
                            messageBody = updatedText;
                            tvMessage.setText(updatedText); // Update active detail text on screen
                            Toast.makeText(LetterDetailActivity.this, "Letter updated! 💕", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(LetterDetailActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Cancel", null);

        builder.create().show();
    }
}