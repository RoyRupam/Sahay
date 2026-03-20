package com.example.sahay.customer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.sahay.databinding.BottomSheetTimeSelectionBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.utils.BookingStatus;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.android.material.chip.Chip;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TimeSelectionBottomSheet extends BottomSheetDialogFragment {

    private BottomSheetTimeSelectionBinding binding;
    private OnTimeSelectedListener listener;
    private String windowType;
    private long selectedDateMillis;
    private String helperId;
    private final List<BookingModel> existingBookings = new ArrayList<>();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface OnTimeSelectedListener {
        void onTimeSelected(String time);
    }

    public static TimeSelectionBottomSheet newInstance(String windowType, long selectedDateMillis, String helperId) {
        TimeSelectionBottomSheet fragment = new TimeSelectionBottomSheet();
        Bundle args = new Bundle();
        args.putString("windowType", windowType);
        args.putLong("selectedDateMillis", selectedDateMillis);
        args.putString("helperId", helperId);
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
            helperId = getArguments().getString("helperId");
        }

        if (helperId != null && !helperId.isEmpty()) {
            fetchHelperBookings();
        } else {
            populateTimeSlots();
        }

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

    private void fetchHelperBookings() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(selectedDateMillis);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Timestamp startOfDay = new Timestamp(cal.getTime());

        cal.add(Calendar.DAY_OF_MONTH, 1);
        Timestamp endOfDay = new Timestamp(cal.getTime());

        db.collection("bookings")
                .whereEqualTo("helperId", helperId)
                .whereIn("status", Arrays.asList(BookingStatus.CONFIRMED.getValue(), BookingStatus.ACTIVE.getValue()))
                .whereGreaterThanOrEqualTo("startTime", startOfDay)
                .whereLessThan("startTime", endOfDay)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    existingBookings.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        existingBookings.add(doc.toObject(BookingModel.class));
                    }
                    populateTimeSlots();
                })
                .addOnFailureListener(e -> {
                    populateTimeSlots();
                });
    }

    private void populateTimeSlots() {
        if (binding == null) return;
        binding.timeChipGroup.removeAllViews();
        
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

            boolean isAvailable = true;

            try {
                Date slotTime = sdf.parse(slot);
                if (slotTime != null) {
                    Calendar slotCal = Calendar.getInstance();
                    slotCal.setTimeInMillis(selectedDateMillis);
                    
                    Calendar timeCal = Calendar.getInstance();
                    timeCal.setTime(slotTime);
                    
                    slotCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
                    slotCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
                    slotCal.set(Calendar.SECOND, 0);
                    slotCal.set(Calendar.MILLISECOND, 0);

                    // Check if slot is in the past (if today)
                    if (isToday) {
                        Calendar bufferCal = Calendar.getInstance();
                        bufferCal.add(Calendar.MINUTE, 30);
                        if (slotCal.before(bufferCal)) {
                            isAvailable = false;
                        }
                    }

                    // Check if slot overlaps with existing bookings
                    if (isAvailable) {
                        for (BookingModel booking : existingBookings) {
                            if (booking.getStartTime() != null && booking.getEndTime() != null) {
                                long slotTimeMillis = slotCal.getTimeInMillis();
                                long startMillis = booking.getStartTime().toDate().getTime();
                                long endMillis = booking.getEndTime().toDate().getTime();
                                // add buffer after booking
                                endMillis += 30 * 60 * 1000; // 30 min travel buffer

                                // If slot is inside [start, end]
                                if (slotTimeMillis >= startMillis && slotTimeMillis < endMillis) {
                                    isAvailable = false;
                                    break;
                                }
                            }
                        }
                    }
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }

            if (!isAvailable) {
                chip.setEnabled(false);
                chip.setAlpha(0.4f);
                chip.setCheckable(false);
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