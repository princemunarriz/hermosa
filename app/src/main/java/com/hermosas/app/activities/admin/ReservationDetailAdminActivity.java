package com.hermosas.app.activities.admin;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.hermosas.app.R;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.models.Reservation;
import com.hermosas.app.utils.DateUtils;

public class ReservationDetailAdminActivity extends AppCompatActivity {

    private int reservationId;
    private DatabaseHelper dbHelper;
    private Reservation reservation;

    private TextView tvStatusLabel, tvStatusDesc, tvNoActions;
    private ImageView ivStatusIcon;
    private View layoutStatusBanner, layoutAdminActions;
    private Button btnConfirm, btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation_detail_admin);

        reservationId = getIntent().getIntExtra("reservation_id", -1);
        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        ivStatusIcon = findViewById(R.id.iv_status_icon);
        tvStatusLabel = findViewById(R.id.tv_status_label);
        tvStatusDesc = findViewById(R.id.tv_status_desc);
        layoutStatusBanner = findViewById(R.id.layout_status_banner);
        layoutAdminActions = findViewById(R.id.layout_admin_actions);
        tvNoActions = findViewById(R.id.tv_no_actions);
        btnConfirm = findViewById(R.id.btn_confirm);
        btnCancel = findViewById(R.id.btn_cancel);

        btnConfirm.setOnClickListener(v -> showStatusDialog("confirmed"));
        btnCancel.setOnClickListener(v -> showStatusDialog("cancelled"));

        loadReservationDetails();
    }

    private void loadReservationDetails() {
        new LoadReservationTask().execute();
    }

    private void showStatusDialog(String status) {
        String action = status.equals("confirmed") ? "confirm" : "cancel";
        new AlertDialog.Builder(this)
                .setTitle(status.substring(0, 1).toUpperCase() + status.substring(1) + " Reservation?")
                .setMessage("Are you sure you want to " + action + " this reservation?")
                .setPositiveButton("Yes", (dialog, which) -> new UpdateStatusTask(status).execute())
                .setNegativeButton("No", null)
                .show();
    }

    private void setRow(int id, String label, String value) {
        View row = findViewById(id);
        ((TextView) row.findViewById(R.id.tv_label)).setText(label);
        ((TextView) row.findViewById(R.id.tv_value)).setText(value);
    }

    private class LoadReservationTask extends AsyncTask<Void, Void, Reservation> {
        @Override
        protected Reservation doInBackground(Void... voids) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(DatabaseHelper.TABLE_RESERVATIONS, null,
                    DatabaseHelper.KEY_ID + "=?", new String[]{String.valueOf(reservationId)},
                    null, null, null);

            if (cursor != null && cursor.moveToFirst()) {
                Reservation res = new Reservation(
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_ID)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_CUSTOMER_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_CONTACT_NUMBER)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_EVENT_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_EVENT_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_EVENT_TIME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_PACKAGE_TYPE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_GUESTS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_NOTES)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_STATUS)),
                        cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_CREATED_AT)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_PACKAGE_PRICE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_EXTENSION_HOURS)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TOTAL_AMOUNT))
                );
                cursor.close();
                return res;
            }
            return null;
        }

        @Override
        protected void onPostExecute(Reservation res) {
            if (res == null) {
                Toast.makeText(ReservationDetailAdminActivity.this, "Error loading details", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            reservation = res;
            updateUI();
        }
    }

    private void updateUI() {
        String status = reservation.getStatus().toLowerCase();
        tvStatusLabel.setText(status.toUpperCase());
        
        int bannerColor;
        int iconRes;
        String desc;

        if (status.equals("confirmed")) {
            bannerColor = Color.parseColor("#E8F5E9");
            iconRes = R.drawable.ic_check_circle;
            desc = "This reservation has been confirmed!";
            btnConfirm.setVisibility(View.GONE);
            btnCancel.setText("MARK AS CANCELLED");
            btnCancel.setVisibility(View.VISIBLE);
            tvNoActions.setVisibility(View.GONE);
        } else if (status.equals("cancelled")) {
            bannerColor = Color.parseColor("#F5F5F5");
            iconRes = R.drawable.ic_cancel;
            desc = "This reservation has been cancelled.";
            layoutAdminActions.setVisibility(View.GONE);
            tvNoActions.setVisibility(View.VISIBLE);
        } else {
            bannerColor = Color.parseColor("#FFF8E1");
            iconRes = R.drawable.ic_hourglass;
            desc = "This reservation is pending confirmation.";
            btnConfirm.setVisibility(View.VISIBLE);
            btnCancel.setVisibility(View.VISIBLE);
            btnCancel.setText("CANCEL RESERVATION");
            tvNoActions.setVisibility(View.GONE);
        }

        layoutStatusBanner.setBackgroundColor(bannerColor);
        ivStatusIcon.setImageResource(iconRes);
        tvStatusDesc.setText(desc);

        setRow(R.id.row_id, "Reservation ID", "#" + reservation.getId());
        setRow(R.id.row_event, "Event Type", reservation.getEventType());
        setRow(R.id.row_customer, "Customer Name", reservation.getCustomerName());
        setRow(R.id.row_contact, "Contact Number", reservation.getContactNumber());
        setRow(R.id.row_email, "Email Address", reservation.getEmail());
        setRow(R.id.row_date, "Event Date", DateUtils.formatDate(reservation.getEventDate()));
        setRow(R.id.row_time, "Event Time", DateUtils.formatTime(reservation.getEventTime()));
        setRow(R.id.row_guests, "Number of Guests", String.valueOf(reservation.getNumberOfGuests()));
        setRow(R.id.row_package, "Package Type", reservation.getPackageType());
        setRow(R.id.row_total, "Total Amount", "₱" + String.format("%,d", reservation.getTotalAmount()));
        setRow(R.id.row_notes, "Special Notes", reservation.getNotes().isEmpty() ? "None" : reservation.getNotes());
        setRow(R.id.row_submitted, "Date Submitted", reservation.getCreatedAt());
    }

    private class UpdateStatusTask extends AsyncTask<Void, Void, Boolean> {
        private String newStatus;
        UpdateStatusTask(String status) { this.newStatus = status; }

        @Override
        protected Boolean doInBackground(Void... voids) {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_STATUS, newStatus);
            int rows = db.update(DatabaseHelper.TABLE_RESERVATIONS, values,
                    DatabaseHelper.KEY_ID + "=?", new String[]{String.valueOf(reservationId)});
            return rows > 0;
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(ReservationDetailAdminActivity.this, "Status updated.", Toast.LENGTH_SHORT).show();
                loadReservationDetails();
            }
        }
    }
}
