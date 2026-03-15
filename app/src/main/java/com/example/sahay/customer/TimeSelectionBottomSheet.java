package com.example.sahay.customer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.sahay.databinding.BottomSheetTimeSelectionBinding;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TimeSelectionBottomSheet extends BottomSheetDialogFragment {

    private BottomSheetTimeSelectionBinding binding;
    private OnTimeSelectedListener listener;
    private String windowType;
    private long selectedDateMillis;

    public interface OnTimeSelectedListener {
        void onTimeSelected(String time);
    }

    public static TimeSelectionBottomSheet newInstance(String windowType, long selectedDateMillis) {
        TimeSelectionBottomSheet fragment = new TimeSelectionBottomSheet();
        Bundle args = new Bundle();
        args.putString("windowType", windowType);
        args.putLong("selectedDateMillis", selectedDateMillis);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnTimeSelectedListener(OnTimeSelectedListener listener) {
        this.listener = listener;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = BottomSheetTimeSelectionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            windowType = getArguments().getString("windowType");
            selectedDateMillis = getArguments().getLong("selectedDateMillis");
        }

        populateTimeSlots();

        binding.confirmButton.setOnClickListener(v -> {
            int checkedId = binding.timeChipGroup.getCheckedChipId();
            if (checkedId != -1) {
                Chip selectedChip = binding.timeChipGroup.findViewById(checkedId);
                String selectedTime = selectedChip.getText().toString();
                if (listener != null) {
                    listener.onTimeSelected(selectedTime);
                }
                dismiss();
            } else {
                Toast.makeText(getContext(), "Please select a time slot", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void populateTimeSlots() {
        List<String> slots = getSlots();

        Calendar now = Calendar.getInstance();
        Calendar selectedDate = Calendar.getInstance();
        selectedDate.setTimeInMillis(selectedDateMillis);
        
        boolean isToday = now.get(Calendar.YEAR) == selectedDate.get(Calendar.YEAR) &&
                          now.get(Calendar.DAY_OF_YEAR) == selectedDate.get(Calendar.DAY_OF_YEAR);
        
        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());

        for (String slot : slots) {
            Chip chip = new Chip(getContext());
            chip.setText(slot);
            chip.setCheckable(true);
            chip.setClickable(true);

            if (isToday) {
                try {
                    Date slotTime = sdf.parse(slot);
                    if (slotTime != null) {
                        Calendar slotCal = Calendar.getInstance();
                        slotCal.setTime(slotTime);
                        
                        // Set slotCal to today
                        Calendar compareCal = Calendar.getInstance();
                        compareCal.set(Calendar.HOUR_OF_DAY, slotCal.get(Calendar.HOUR_OF_DAY));
                        compareCal.set(Calendar.MINUTE, slotCal.get(Calendar.MINUTE));
                        compareCal.set(Calendar.SECOND, 0);

                        // Current time + 30 mins buffer
                        Calendar bufferCal = Calendar.getInstance();
                        bufferCal.add(Calendar.MINUTE, 30);

                        if (compareCal.before(bufferCal)) {
                            chip.setEnabled(false);
                            chip.setAlpha(0.4f);
                            chip.setCheckable(false);
                        }
                    }
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }

            binding.timeChipGroup.addView(chip);
        }
    }

    @NonNull
    private List<String> getSlots() {
        List<String> slots = new ArrayList<>();
        if ("Morning".equalsIgnoreCase(windowType)) {
            slots.add("08:00 AM");
            slots.add("08:30 AM");
            slots.add("09:00 AM");
            slots.add("09:30 AM");
            slots.add("10:00 AM");
            slots.add("10:30 AM");
            slots.add("11:00 AM");
            slots.add("11:30 AM");
        } else if ("Afternoon".equalsIgnoreCase(windowType)) {
            slots.add("12:00 PM");
            slots.add("12:30 PM");
            slots.add("01:00 PM");
            slots.add("01:30 PM");
            slots.add("02:00 PM");
            slots.add("02:30 PM");
            slots.add("03:00 PM");
            slots.add("03:30 PM");
        } else if ("Evening".equalsIgnoreCase(windowType)) {
            slots.add("04:00 PM");
            slots.add("04:30 PM");
            slots.add("05:00 PM");
            slots.add("05:30 PM");
            slots.add("06:00 PM");
            slots.add("06:30 PM");
            slots.add("07:00 PM");
        }
        return slots;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}