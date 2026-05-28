package com.hermosas.app.activities.customer;

import android.app.TimePickerDialog;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.hermosas.app.R;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.utils.DateUtils;
import com.hermosas.app.utils.SessionManager;
import com.hermosas.app.utils.ValidationUtils;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class MakeReservationActivity extends AppCompatActivity {

    private TextInputEditText etCustomerName, etContactNumber, etEmail, etGuests, etExtension, etDate, etTime, etNotes;
    private AutoCompleteTextView actvEventType, actvPackageType;
    private TextView tvPackageHelper, tvSummaryPackage, tvSummaryTime, tvSummaryGuests, tvSummaryExtension, tvSummaryTotal, tvAvailabilityStatus;
    private CalendarView calendarView;
    private Button btnSubmit;
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private Calendar calendar = Calendar.getInstance();
    private int packagePrice = 0;
    private int extensionPrice = 0;
    private int totalAmount = 0;
    private boolean isDateAvailable = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_make_reservation);

        dbHelper = new DatabaseHelper(this);
        session = new SessionManager(this);

        initViews();
        setupDropdowns();
        setupPickers();
        setupRealTimeUpdates();

        HashMap<String, String> user = session.getUserDetails();
        etCustomerName.setText(user.get(SessionManager.KEY_NAME));
        etEmail.setText(user.get(SessionManager.KEY_EMAIL));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        btnSubmit.setOnClickListener(v -> validateAndSubmit());

        // Default to today
        updateSelectedDate(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
    }

    private void initViews() {
        etCustomerName = findViewById(R.id.et_customer_name);
        etContactNumber = findViewById(R.id.et_contact_number);
        etEmail = findViewById(R.id.et_email);
        actvEventType = findViewById(R.id.actv_event_type);
        etGuests = findViewById(R.id.et_guests);
        actvPackageType = findViewById(R.id.actv_package_type);
        tvPackageHelper = findViewById(R.id.tv_package_helper);
        etExtension = findViewById(R.id.et_extension);
        etDate = findViewById(R.id.et_date);
        etTime = findViewById(R.id.et_time);
        etNotes = findViewById(R.id.et_notes);
        calendarView = findViewById(R.id.calendar_view);
        tvAvailabilityStatus = findViewById(R.id.tv_availability_status);
        btnSubmit = findViewById(R.id.btn_submit);

        tvSummaryPackage = findViewById(R.id.tv_summary_package);
        tvSummaryTime = findViewById(R.id.tv_summary_time);
        tvSummaryGuests = findViewById(R.id.tv_summary_guests);
        tvSummaryExtension = findViewById(R.id.tv_summary_extension);
        tvSummaryTotal = findViewById(R.id.tv_summary_total);
    }

    private void setupDropdowns() {
        String[] eventTypes = {"Birthday", "Wedding", "Debut", "Anniversary", "Corporate Event", "Baby Shower", "Christening", "Reunion", "Other"};
        ArrayAdapter<String> adapterEvent = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, eventTypes);
        actvEventType.setAdapter(adapterEvent);

        String[] packageTypes = {"Morning Package", "Evening Package", "Custom / Extension"};
        ArrayAdapter<String> adapterPackage = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, packageTypes);
        actvPackageType.setAdapter(adapterPackage);

        actvPackageType.setOnItemClickListener((parent, view, position, id) -> {
            String selected = (String) parent.getItemAtPosition(position);
            updatePackageDetails(selected);
        });
    }

    private void updatePackageDetails(String packageType) {
        tvPackageHelper.setVisibility(View.VISIBLE);
        if (packageType.equals("Morning Package")) {
            packagePrice = 18000;
            etTime.setText("10:00 AM");
            tvPackageHelper.setText("Includes 10:00 AM–5:00 PM • ₱18,000");
            tvSummaryTime.setText("10:00 AM - 5:00 PM");
        } else if (packageType.equals("Evening Package")) {
            packagePrice = 20000;
            etTime.setText("03:00 PM");
            tvPackageHelper.setText("Includes 3:00 PM–10:00 PM • ₱20,000");
            tvSummaryTime.setText("3:00 PM - 10:00 PM");
        } else {
            packagePrice = 0;
            tvPackageHelper.setText("Custom rate applies");
            tvSummaryTime.setText("Custom");
        }
        tvSummaryPackage.setText(packageType);
        updateTotal();
    }

    private void setupPickers() {
        calendarView.setMinDate(System.currentTimeMillis() - 1000);
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            updateSelectedDate(year, month, dayOfMonth);
        });

        etTime.setOnClickListener(v -> {
            TimePickerDialog timePicker = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                calendar.set(Calendar.MINUTE, minute);
                SimpleDateFormat sdf = new SimpleDateFormat("h:mm a", Locale.getDefault());
                etTime.setText(sdf.format(calendar.getTime()));
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), false);
            timePicker.show();
        });
    }

    private void updateSelectedDate(int year, int month, int dayOfMonth) {
        calendar.set(year, month, dayOfMonth);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String selectedDate = sdf.format(calendar.getTime());
        etDate.setText(selectedDate);
        new CheckAvailabilityTask(selectedDate).execute();
    }

    private void setupRealTimeUpdates() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                updateTotal();
            }
        };
        etGuests.addTextChangedListener(watcher);
        etExtension.addTextChangedListener(watcher);
    }

    private void updateTotal() {
        tvSummaryGuests.setText(etGuests.getText().toString().isEmpty() ? "-" : etGuests.getText().toString());
        
        int extensionHours = 0;
        try {
            extensionHours = Integer.parseInt(etExtension.getText().toString());
        } catch (NumberFormatException ignored) {}
        
        extensionPrice = extensionHours * 1000;
        tvSummaryExtension.setText("₱" + String.format("%,d", extensionPrice));
        
        totalAmount = packagePrice + extensionPrice;
        tvSummaryTotal.setText("₱" + String.format("%,d", totalAmount));
    }

    private void validateAndSubmit() {
        if (!isDateAvailable) {
            Toast.makeText(this, "The selected date is not available.", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etCustomerName.getText().toString().trim();
        String contact = etContactNumber.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String eventType = actvEventType.getText().toString();
        String guestsStr = etGuests.getText().toString().trim();
        String packageType = actvPackageType.getText().toString();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();

        if (!ValidationUtils.isNotEmpty(name) || !ValidationUtils.isNotEmpty(contact) || 
            !ValidationUtils.isNotEmpty(email) || !ValidationUtils.isNotEmpty(eventType) || 
            !ValidationUtils.isNotEmpty(guestsStr) || !ValidationUtils.isNotEmpty(packageType) || 
            !ValidationUtils.isNotEmpty(date) || !ValidationUtils.isNotEmpty(time)) {
            Toast.makeText(this, "Please fill in all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        new SubmitReservationTask(name, contact, email, eventType, Integer.parseInt(guestsStr), packageType, date, time).execute();
    }

    private class CheckAvailabilityTask extends AsyncTask<String, Void, String> {
        private String date;

        CheckAvailabilityTask(String date) {
            this.date = date;
        }

        @Override
        protected String doInBackground(String... params) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            
            // 1. Check blocked slots
            Cursor cursor = db.query(DatabaseHelper.TABLE_AVAILABLE_SLOTS, null,
                    DatabaseHelper.KEY_SLOT_DATE + "=? AND " + DatabaseHelper.KEY_IS_AVAILABLE + "=0",
                    new String[]{date}, null, null, null);
            if (cursor != null && cursor.getCount() > 0) {
                cursor.close();
                return "Unavailable (Blocked)";
            }
            if (cursor != null) cursor.close();

            // 2. Check confirmed reservations
            cursor = db.query(DatabaseHelper.TABLE_RESERVATIONS, null,
                    DatabaseHelper.KEY_EVENT_DATE + "=? AND " + DatabaseHelper.KEY_STATUS + "='confirmed'",
                    new String[]{date}, null, null, null);
            if (cursor != null && cursor.getCount() > 0) {
                cursor.close();
                return "Unavailable (Fully Booked)";
            }
            if (cursor != null) cursor.close();

            return "Available";
        }

        @Override
        protected void onPostExecute(String status) {
            tvAvailabilityStatus.setText(status);
            if (status.equals("Available")) {
                tvAvailabilityStatus.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
                isDateAvailable = true;
            } else {
                tvAvailabilityStatus.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
                isDateAvailable = false;
            }
        }
    }

    private class SubmitReservationTask extends AsyncTask<Void, Void, String> {
        private String name, contact, email, eventType, packageType, date, time;
        private int guests;

        SubmitReservationTask(String name, String contact, String email, String eventType, int guests, String packageType, String date, String time) {
            this.name = name;
            this.contact = contact;
            this.email = email;
            this.eventType = eventType;
            this.guests = guests;
            this.packageType = packageType;
            this.date = date;
            this.time = time;
        }

        @Override
        protected String doInBackground(Void... voids) {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            android.content.ContentValues values = new android.content.ContentValues();
            values.put(DatabaseHelper.KEY_USER_ID, session.getUserDetails().get(SessionManager.KEY_USER_ID));
            values.put(DatabaseHelper.KEY_CUSTOMER_NAME, name);
            values.put(DatabaseHelper.KEY_CONTACT_NUMBER, contact);
            values.put(DatabaseHelper.KEY_EMAIL, email);
            values.put(DatabaseHelper.KEY_EVENT_TYPE, eventType);
            values.put(DatabaseHelper.KEY_EVENT_DATE, date);
            values.put(DatabaseHelper.KEY_EVENT_TIME, time);
            values.put(DatabaseHelper.KEY_PACKAGE_TYPE, packageType);
            values.put(DatabaseHelper.KEY_GUESTS, guests);
            values.put(DatabaseHelper.KEY_NOTES, etNotes.getText().toString());
            values.put(DatabaseHelper.KEY_STATUS, "pending");
            values.put(DatabaseHelper.KEY_CREATED_AT, DateUtils.getCurrentTimestamp());
            values.put(DatabaseHelper.KEY_PACKAGE_PRICE, packagePrice);
            int extensionHours = 0;
            try { extensionHours = Integer.parseInt(etExtension.getText().toString()); } catch (Exception e) {}
            values.put(DatabaseHelper.KEY_EXTENSION_HOURS, extensionHours);
            values.put(DatabaseHelper.KEY_TOTAL_AMOUNT, totalAmount);

            long id = db.insert(DatabaseHelper.TABLE_RESERVATIONS, null, values);
            return id != -1 ? "success" : "Error submitting reservation.";
        }

        @Override
        protected void onPostExecute(String result) {
            if (result.equals("success")) {
                new AlertDialog.Builder(MakeReservationActivity.this)
                        .setTitle("Reservation Submitted")
                        .setMessage("Your reservation has been submitted. We will notify you once it's confirmed.")
                        .setPositiveButton("OK", (dialog, which) -> finish())
                        .show();
            } else {
                Toast.makeText(MakeReservationActivity.this, result, Toast.LENGTH_LONG).show();
            }
        }
    }
}
