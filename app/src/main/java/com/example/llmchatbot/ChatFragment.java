package com.example.llmchatbot;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.room.Room;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

public class ChatFragment extends Fragment {

    private MessageAdapter messageAdapter;
    private MessageDao messageDao;
    private String username;

    public ChatFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_chat, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Get Bundle
        Bundle args = getArguments();
        if (args != null)
        {
            username = args.getString("username");
        }

        // Build Database
        AppDatabase db = Room.databaseBuilder(requireContext(),
                        AppDatabase.class, "message-db")
                .allowMainThreadQueries()
                .build();

        messageDao = db.messageDao();

        // Elements
        TextView usernameText = view.findViewById(R.id.text_username);
        RecyclerView messageRecycler = view.findViewById(R.id.recycler_messages);
        EditText messageInput = view.findViewById(R.id.input_message);
        Button sendButton = view.findViewById(R.id.button_send);

        // Data
        usernameText.setText(username);
        List<Message> messages = messageDao.getAllByUsername(username);
        messageAdapter = new MessageAdapter(messages);
        messageRecycler.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false));
        messageRecycler.setAdapter(messageAdapter);
        messageRecycler.scrollToPosition(messageAdapter.getItemCount() - 1);

        if (messages.isEmpty())
        {
            Message welcomeMessage = new Message(username, "Welcome " + username + "!", "bot", System.currentTimeMillis());
            messageDao.insert(welcomeMessage);
            refreshMessages(messageRecycler);
        }

        // Listeners
        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Validate
                if (messageInput.getText().toString().trim().isEmpty())
                {
                    Toast.makeText(getContext(), "Enter a message!", Toast.LENGTH_SHORT).show();
                    return;
                }

                String messageText = messageInput.getText().toString().trim();
                messageInput.setText("");

                // Build Object
                Message userMessage = new Message(username, messageText, "user", System.currentTimeMillis());

                messageDao.insert(userMessage);
                refreshMessages(messageRecycler);

                sendMessageToBot(messageText, messageRecycler);
            }
        });
    }

    private void sendMessageToBot(String messageText, RecyclerView messageRecycler) {
        // Use a separate thread from UI so chat operations happen in the background
        new Thread(() -> {
            String botReply;

            try {
                // Build Request (backend on port:3000, endpoint:chat)
                URL url = new URL("http://10.0.2.2:3000/chat");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setDoOutput(true);

                // Build JSON Body
                JSONObject requestBody = new JSONObject();
                requestBody.put("username", username);
                requestBody.put("message", messageText);

                // Send to the backend
                OutputStream outputStream = connection.getOutputStream();
                outputStream.write(requestBody.toString().getBytes());
                outputStream.flush();
                outputStream.close();


                // Read backends response
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null)
                {
                    response.append(line);
                }

                reader.close();

                // Convert raw res into JSON and store into botReply
                JSONObject responseBody = new JSONObject(response.toString());
                botReply = responseBody.getString("reply");
            }
            catch (Exception e)
            {
                botReply = "Connection error, please try again later or contact support.";
            }

            // Store the reply as final so our runnable works
            final String finalBotReply = botReply;

            // Run a method on the UI thread, in this case we store our chatbots reply and refresh our recycler
            requireActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    // Build Object
                    Message botMessage = new Message(username, finalBotReply, "bot", System.currentTimeMillis());

                    messageDao.insert(botMessage);
                    refreshMessages(messageRecycler);
                }
            });
        }).start();
    }

    private void refreshMessages(RecyclerView messageRecycler) {
        // Get all messages by the user
        List<Message> messages = messageDao.getAllByUsername(username);
        // Update adapter
        messageAdapter.setMessages(messages);
        // Auto scroll to the new message for UX
        messageRecycler.scrollToPosition(messageAdapter.getItemCount() - 1);
    }
}
