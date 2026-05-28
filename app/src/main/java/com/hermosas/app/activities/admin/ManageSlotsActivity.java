package com.hermosas.app.activities.admin;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.hermosas.app.R;
import com.hermosas.app.adapters.SlotAdapter;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.models.AvailableSlot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ManageSlotsActivity extends AppCompatActivity {

    private TextInputEditText etDate, etNotes;
    private Button btnBlock, btnUnblock;
    private RecyclerView rvBlockedSlots;
    private SlotAdapter adapter;
    private List<AvailableSlot> blockedSlots = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private TextView tvNoBlocked, tvAdminDateStatus;
    private CalendarView calendarView;
    private Calendar calendar = Calendar.getInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_slots);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        etDate = findViewById(R.id.et_slot_date);
        etNotes = findViewById(R.id.et_slot_notes);
        btnBlock = findViewById(R.id.btn_block);
        btnUnblock = findViewById(R.id.btn_unblock);
        rvBlockedSlots = findViewById(R.id.rv_blocked_slots);
        tvNoBlocked = findViewById(R.id.tv_no_blocked);
        calendarView = findViewById(R.id.calendar_view_admin);
        tvAdminDateStatus = findViewById(R.id.tv_admin_date_status);

        rvBlockedSlots.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SlotAdapter(this, blockedSlots, slot -> showUnblockConfirmation(slot));
        rvBlockedSlots.setAdapter(adapter);

        setupCalendar();
        
        btnBlock.setOnClickListener(v -> handleBlock(0));
        btnUnblock.setOnClickListener(v -> handleBlock(1));

        loadBlockedSlots();
        
        // Initialize with today's date
        updateSelectedDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
    }

    private void setupCalendar() {
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            updateSelectedDate(year, month, dayOfMonth);
        });
    }

    private void updateSelectedDate(int year, int month, int dayOfMonth) {
        calendar.set(year, month, dayOfMonth);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String selectedDate = sdf.format(calendar.getTime());
        etDate.setText(selectedDate);
        new CheckDateStatusTask(selectedDate).execute();
    }

    private void handleBlock(int isAvailable) {
        String date = etDate.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        if (date.isEmpty()) {
            Toast.makeText(this, "Please select a date from the calendar", Toast.LENGTH_SHORT).show();
            return;
        }

        new UpdateSlotTask(date, isAvailable, notes).execute();
    }

    private void showUnblockConfirmation(AvailableSlot slot) {
        new AlertDialog.Builder(this)
                .setTitle("Unblock Date?")
                .setMessage("Are you sure you want to make " + slot.getSlotDate() + " available again?")
                .setPositiveButton("Unblock", (dialog, which) -> {
                    new UpdateSlotTask(slot.getSlotDate(), 1, "").execute();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadBlockedSlots() {
        new LoadSlotsTask().execute();
    }

    private class CheckDateStatusTask extends AsyncTask<Void, Void, String> {
        private String date;

        CheckDateStatusTask(String date) {
            this.date = date;
        }

        @Override
        protected String doInBackground(Void... voids) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            
            // 1. Check if manually blocked
            Cursor cursor = db.query(DatabaseHelper.TABLE_AVAILABLE_SLOTS, new String[]{DatabaseHelper.KEY_NOTES},
                    DatabaseHelper.KEY_SLOT_DATE + "=? AND " + DatabaseHelper.KEY_IS_AVAILABLE + "=0",
                    new String[]{date}, null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                String notes = cursor.getString(0);
                cursor.close();
                return "Status: Blocked" + (notes.isEmpty() ? "" : " (" + notes + ")");
            }
            if (cursor != null) cursor.close();

            // 2. Check if has confirmed reservations
            cursor = db.query(DatabaseHelper.TABLE_RESERVATIONS, new String[]{DatabaseHelper.KEY_CUSTOMER_NAME},
                    DatabaseHelper.KEY_EVENT_DATE + "=? AND " + DatabaseHelper.KEY_STATUS + "='confirmed'",
                    new String[]{date}, null, null, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                String customer = cursor.getString(0);
                cursor.close();
                return "Status: Fully Booked (Confirmed for " + customer + ")";
            }
            if (cursor != null) cursor.close();

            return "Status: Available";
        }

        @Override
        protected void onPostExecute(String status) {
            tvAdminDateStatus.setText(status);
            if (status.contains("Available")) {
                tvAdminDateStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } else {
                tvAdminDateStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            }
        }
    }

    private class LoadSlotsTask extends AsyncTask<Void, Void, List<AvailableSlot>> {
        @Override
        protected List<AvailableSlot> doInBackground(Void... voids) {
            List<AvailableSlot> list = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(DatabaseHelper.TABLE_AVAILABLE_SLOTS, null,
                    DatabaseHelper.KEY_IS_AVAILABLE + "=0", null, null, null, DatabaseHelper.KEY_SLOT_DATE + " ASC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(new AvailableSlot(
                            cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_SLOT_DATE)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_IS_AVAILABLE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOTES))
                    ));
                } while (cursor.moveToNext());
                cursor.close();
            }
            return list;
        }

        @Override
        protected void onPostExecute(List<AvailableSlot> list) {
            blockedSlots.clear();
            blockedSlots.addAll(list);
            adapter.notifyDataSetChanged();
            tvNoBlocked.setVisibility(blockedSlots.isEmpty() ? View.VISIBLE : View.GONE);
        }
    }

    private class UpdateSlotTask extends AsyncTask<Void, Void, String> {
        private String date, notes;
        private int isAvailable;

        UpdateSlotTask(String date, int isAvailable, String notes) {
            this.date = date;
            this.isAvailable = isAvailable;
            this.notes = notes;
        }

        @Override
        protected String doInBackground(Void... voids) {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            
            // Check if date exists in blocked table
            Cursor cursor = db.query(DatabaseHelper.TABLE_AVAILABLE_SLOTS, null,
                    DatabaseHelper.KEY_SLOT_DATE + "=?", new String[]{date}, null, null, null);
            
            boolean exists = cursor != null && cursor.getCount() > 0;
            if (cursor != null) cursor.close();

            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_IS_AVAILABLE, isAvailable);
            values.put(DatabaseHelper.KEY_NOTES, notes);

            if (exists) {
                db.update(DatabaseHelper.TABLE_AVAILABLE_SLOTS, values, DatabaseHelper.KEY_SLOT_DATE + "=?", new String[]{date});
            } else {
                if (isAvailable == 1) return "Date is already available.";
                values.put(DatabaseHelper.KEY_SLOT_DATE, date);
                db.insert(DatabaseHelper.TABLE_AVAILABLE_SLOTS, null, values);
            }
            return "success";
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.equals("success")) {
                Snackbar.make(btnBlock, "Availability updated.", Snackbar.LENGTH_SHORT).show();
                etNotes.setText("");
                loadBlockedSlots();
                new CheckDateStatusTask(date).execute(); // Refresh status text
            } else {
                Toast.makeText(ManageSlotsActivity.this, result, Toast.LENGTH_SHORT).show();
            }
        }
    }
}
