package com.example.prc;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddMomentActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 100;
    private ImageView ivSelectPhoto;
    private EditText etCaption;
    private Button btnSave;
    private Uri selectedImageUri = null;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_moment);

        dbHelper = new DatabaseHelper(this);
        ivSelectPhoto = findViewById(R.id.iv_select_photo);
        etCaption = findViewById(R.id.et_moment_caption);
        btnSave = findViewById(R.id.btn_save_moment);

        // ==========================================
        // PASTED IN HERE (Lines 34 to 43)
        // ==========================================
        ivSelectPhoto.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String caption = etCaption.getText().toString().trim();
                String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

                if (selectedImageUri == null) {
                    Toast.makeText(AddMomentActivity.this, "Please select a photo first!", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (caption.isEmpty()) {
                    Toast.makeText(AddMomentActivity.this, "Please add a caption text!", Toast.LENGTH_SHORT).show();
                    return;
                }

                boolean isSaved = dbHelper.addMoment(selectedImageUri.toString(), caption, date);
                if (isSaved) {
                    Toast.makeText(AddMomentActivity.this, "Moment Added! ✨", Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                } else {
                    Toast.makeText(AddMomentActivity.this, "Database insertion failed", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImageUri = data.getData();

            // FIX: Take the permanent permissions here so it doesn't close on you!
            final int takeFlags = data.getFlags() & (Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            try {
                getContentResolver().takePersistableUriPermission(selectedImageUri, takeFlags);
            } catch (SecurityException e) {
                e.printStackTrace();
            }

            ivSelectPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivSelectPhoto.setImageURI(selectedImageUri);
        }
    }
}