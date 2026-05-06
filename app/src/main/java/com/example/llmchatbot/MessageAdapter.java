package com.example.llmchatbot;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {

    private List<Message> messages;

    public MessageAdapter(List<Message> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(MessageViewHolder holder, int position) {
        Message message = messages.get(position);

        holder.messageText.setText(message.message);

        SimpleDateFormat format = new SimpleDateFormat("h:mm a", Locale.getDefault());
        String formattedTime = format.format(new Date(message.dateTime));
        holder.timeText.setText(formattedTime);

        if (message.sender.equals("user"))
        {
            holder.messageRoot.setGravity(Gravity.END);
            holder.senderText.setText("U");
        }
        else
        {
            holder.messageRoot.setGravity(Gravity.START);
            holder.senderText.setText("✨");
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout messageRoot;
        TextView senderText;
        TextView messageText;
        TextView timeText;

        public MessageViewHolder(View itemView) {
            super(itemView);
            messageRoot = itemView.findViewById(R.id.message_root);
            senderText = itemView.findViewById(R.id.message_sender);
            messageText = itemView.findViewById(R.id.message_text);
            timeText = itemView.findViewById(R.id.message_time);
        }
    }

    public void setMessages(List<Message> messages) {
        this.messages = messages;
        notifyDataSetChanged();
    }
}
