package com.example.prc;

import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MomentDetailActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moment_detail);

        ImageView ivImage = findViewById(R.id.iv_detail_image);
        TextView tvDate = findViewById(R.id.tv_detail_date);
        TextView tvCaption = findViewById(R.id.tv_detail_caption);


        String imagePath = getIntent().getStringExtra("image_path");
        String caption = getIntent().getStringExtra("caption");
        String date = getIntent().getStringExtra("date");


        if (imagePath != null) {
            ivImage.setImageURI(Uri.parse(imagePath));
        }
        tvDate.setText("Captured on: " + date);
        tvCaption.setText(caption);
    }
}