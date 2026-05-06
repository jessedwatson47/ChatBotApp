package com.example.llmchatbot;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginFragment extends Fragment {

    public LoginFragment() {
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
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Elements
        EditText usernameInput = view.findViewById(R.id.input_username);
        Button goButton = view.findViewById(R.id.button_go);

        // Listeners
        goButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Validate
                if (usernameInput.getText().toString().trim().isEmpty())
                {
                    Toast.makeText(getContext(), "Username must be valid", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Create Bundle
                Bundle bundle = new Bundle();
                bundle.putString("username", usernameInput.getText().toString().trim());

                var navController = NavHostFragment.findNavController(LoginFragment.this);
                navController.navigate(R.id.chatFragment, bundle);
            }
        });
    }
}
