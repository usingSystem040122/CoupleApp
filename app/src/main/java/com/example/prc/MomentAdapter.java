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

public class MomentAdapter extends RecyclerView.Adapter<MomentAdapter.MomentViewHolder> {

    private ArrayList<String> imagePaths;
    private ArrayList<String> captions;
    private ArrayList<String> dates;

    public MomentAdapter(ArrayList<String> imagePaths, ArrayList<String> captions, ArrayList<String> dates) {
        this.imagePaths = imagePaths;
        this.captions = captions;
        this.dates = dates;
    }

    @NonNull
    @Override
    public MomentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_moment, parent, false);
        return new MomentViewHolder(v);
    }

    // =========================================================================
    // UPDATED ONBINDVIEWHOLDER WITH "SEE MORE..." LOGIC
    // =========================================================================
    @Override
    public void onBindViewHolder(@NonNull MomentViewHolder holder, int position) {
        final String currentImg = imagePaths.get(position);
        final String currentCaption = captions.get(position);
        final String currentDate = dates.get(position);

        if (currentCaption.length() > 90) {
            String shortPreview = currentCaption.substring(0, 85) + "... (See More...)";
            holder.tvCaption.setText(shortPreview);
        } else {
            holder.tvCaption.setText(currentCaption);
        }

        holder.tvDate.setText(currentDate);

        // =========================================================================
        // OPTIMIZATION: Smooth out timeline scroll frame rendering using Glide
        // =========================================================================
        com.bumptech.glide.Glide.with(holder.itemView.getContext())
                .load(Uri.parse(currentImg))
                .centerCrop()
                .override(500, 400) // Slightly larger size optimized for lists
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivPhoto);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context context = v.getContext();
                Intent intent = new Intent(context, MomentDetailActivity.class);
                intent.putExtra("image_path", currentImg);
                intent.putExtra("caption", currentCaption);
                intent.putExtra("date", currentDate);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        if (captions == null) return 0;
        return captions.size();
    }

    public static class MomentViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvCaption, tvDate;

        public MomentViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.iv_moment_img);
            tvCaption = itemView.findViewById(R.id.tv_moment_caption);
            tvDate = itemView.findViewById(R.id.tv_moment_date);
        }
    }
}