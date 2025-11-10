package com.example.livescoreapp;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.DialogFragment;
import java.util.ArrayList;
import java.util.Objects;
import java.util.stream.Collectors;

public class NewBowlerDialogFragment extends DialogFragment {

    public interface NewBowlerDialogListener {
        void onBowlerSelected(String bowlerName);
    }

    private NewBowlerDialogListener listener;
    private Spinner spinnerNewBowler;
    private TextView tvOverStartingInfo;
    private AppCompatButton btnConfirm, btnCancel;

    private ArrayList<String> allBowlers;
    private String previousBowler;
    private int newOverNumber;

    public static NewBowlerDialogFragment newInstance(ArrayList<String> bowlers, String previousBowler, int newOverNumber) {
        NewBowlerDialogFragment fragment = new NewBowlerDialogFragment();
        Bundle args = new Bundle();
        args.putStringArrayList("BOWLERS_LIST", bowlers);
        args.putString("PREVIOUS_BOWLER", previousBowler);
        args.putInt("NEW_OVER_NUMBER", newOverNumber);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            listener = (NewBowlerDialogListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString() + " must implement NewBowlerDialogListener");
        }
        // Ensure dialog style is set to remove default title
        setStyle(DialogFragment.STYLE_NO_TITLE, 0);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Assumes layout file is named dialog_select_bowler.xml
        View view = inflater.inflate(R.layout.dialog_select_bowler, container, false);

        // Get data from arguments
        if (getArguments() != null) {
            allBowlers = getArguments().getStringArrayList("BOWLERS_LIST");
            previousBowler = getArguments().getString("PREVIOUS_BOWLER");
            newOverNumber = getArguments().getInt("NEW_OVER_NUMBER");
        }

        // Initialize Views
        spinnerNewBowler = view.findViewById(R.id.spinner_new_bowler);
        tvOverStartingInfo = view.findViewById(R.id.tv_over_starting_info);
        btnConfirm = view.findViewById(R.id.btn_confirm_bowler);
        btnCancel = view.findViewById(R.id.btn_cancel_bowler_selection);

        // Set up the UI
        tvOverStartingInfo.setText("Starting Over " + newOverNumber);

        // Populate the spinner with bowlers, excluding the previous one
        if (allBowlers != null) {
            // Filter out the previous bowler
            ArrayList<String> availableBowlers = (ArrayList<String>) allBowlers.stream()
                    .filter(b -> !b.equals(previousBowler))
                    .collect(Collectors.toList());

            if (availableBowlers.isEmpty()) {
                // If only one bowler is left (the previous one), still show them as an option
                availableBowlers.add(previousBowler);
                Toast.makeText(getContext(), "Only one bowler available to continue.", Toast.LENGTH_SHORT).show();
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, availableBowlers);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerNewBowler.setAdapter(adapter);
        }

        // Set button click listeners
        btnConfirm.setOnClickListener(v -> {
            if (spinnerNewBowler.getSelectedItem() != null) {
                String selectedBowler = spinnerNewBowler.getSelectedItem().toString();
                listener.onBowlerSelected(selectedBowler); // Send selected bowler back
                dismiss(); // Close the dialog
            } else {
                Toast.makeText(getContext(), "Please select a bowler.", Toast.LENGTH_SHORT).show();
            }
        });

        btnCancel.setOnClickListener(v -> {
            // CRITICAL: If the user cancels, the scoring state is invalid because the over ball count is 0/6.
            // You should typically *force* a selection or handle the score reset in the activity.
            // For now, we simply dismiss the dialog.
            dismiss();
        });

        return view;
    }
}