package com.example.smsreaderapp; // Verify this matches your package name!

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SmsAdapter extends RecyclerView.Adapter<SmsAdapter.SmsViewHolder> {

    private List<SmsModel> smsList;

    public SmsAdapter(List<SmsModel> smsList) {
        this.smsList = smsList;
    }

    @NonNull
    @Override
    public SmsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This inflates the XML layout we created for individual rows
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_sms, parent, false);
        return new SmsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SmsViewHolder holder, int position) {
        // This binds the actual data to the views
        SmsModel currentSms = smsList.get(position);
        holder.senderText.setText(currentSms.getSender());
        holder.messageText.setText(currentSms.getMessage());
    }

    @Override
    public int getItemCount() {
        return smsList.size();
    }

    // This nested class holds the references to the UI elements
    public static class SmsViewHolder extends RecyclerView.ViewHolder {
        TextView senderText, messageText;

        public SmsViewHolder(@NonNull View itemView) {
            super(itemView);
            senderText = itemView.findViewById(R.id.textSender);
            messageText = itemView.findViewById(R.id.textMessage);
        }
    }
}