package com.example.prc;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class LetterAdapter extends RecyclerView.Adapter<LetterAdapter.LetterViewHolder> {

    private ArrayList<String> letterList;
    private ArrayList<String> dateList;
    private ArrayList<Integer> idList; // Tracks the database unique row ID

    // FIXED CONSTRUCTOR: Matches the 3 arguments passed from LetterFragments
    public LetterAdapter(ArrayList<String> letterList, ArrayList<String> dateList, ArrayList<Integer> idList) {
        this.letterList = letterList;
        this.dateList = dateList;
        this.idList = idList;
    }

    @NonNull
    @Override
    public LetterViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_letter, parent, false);
        return new LetterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LetterViewHolder holder, int position) {
        final String currentMessage = letterList.get(position);
        final String currentDate = dateList.get(position);
        final int currentId = idList.get(position); // Extract active database row ID

        // See More... Truncation check
        if (currentMessage.length() > 90) {
            String preview = currentMessage.substring(0, 85) + "... (See More...)";
            holder.tvMessage.setText(preview);
        } else {
            holder.tvMessage.setText(currentMessage);
        }

        holder.tvDate.setText(currentDate);

        // Click individual item row card to see details and edit option
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Context context = v.getContext();
                Intent intent = new Intent(context, LetterDetailActivity.class);

                // Package the unique tracking id over to the detail view activity
                intent.putExtra("letter_id", currentId);
                intent.putExtra("full_message", currentMessage);
                intent.putExtra("message_date", currentDate);

                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        if (letterList == null) return 0;
        return letterList.size();
    }

    public static class LetterViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvDate;

        public LetterViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tv_item_letter_text);
            tvDate = itemView.findViewById(R.id.tv_item_letter_date);
        }
    }
}