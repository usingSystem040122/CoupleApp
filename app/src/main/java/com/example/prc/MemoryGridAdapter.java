package com.example.prc;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class MemoryGridAdapter extends RecyclerView.Adapter<MemoryGridAdapter.GridViewHolder> {

    private Context context;
    private ArrayList<String> images;
    private ArrayList<String> captions;
    private ArrayList<String> dates;

    public MemoryGridAdapter(Context context, ArrayList<String> images, ArrayList<String> captions, ArrayList<String> dates) {
        this.context = context;
        this.images = images;
        this.captions = captions;
        this.dates = dates;
    }

    @NonNull
    @Override
    public GridViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_memory_grid, parent, false);
        return new GridViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GridViewHolder holder, int position) {
        final String imgPath = images.get(position);
        final String captionText = captions.get(position);
        final String dateText = dates.get(position);

        holder.tvDate.setText(dateText);

        // Fixed image load logic pipeline
        com.bumptech.glide.Glide.with(context)
                .load(Uri.parse(imgPath))
                .centerCrop()
                .override(300, 300)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivPhoto);

        // Click individual item card tile layout row to open detailed frame view
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(context, MomentDetailActivity.class);
                intent.putExtra("image_path", imgPath);
                intent.putExtra("caption", captionText);
                intent.putExtra("date", dateText);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    public static class GridViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvDate;

        public GridViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.iv_grid_photo);
            tvDate = itemView.findViewById(R.id.tv_grid_date);
        }
    }
}