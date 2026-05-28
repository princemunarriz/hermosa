package com.hermosas.app.activities.admin;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.ChipGroup;
import com.hermosas.app.R;
import com.hermosas.app.adapters.AdminReservationAdapter;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.models.Reservation;
import java.util.ArrayList;
import java.util.List;

public class ManageReservationsActivity extends AppCompatActivity {

    private RecyclerView rvReservations;
    private AdminReservationAdapter adapter;
    private List<Reservation> allReservations = new ArrayList<>();
    private List<Reservation> displayedReservations = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private TextView tvEmpty;
    private ChipGroup chipGroup;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_reservations);

        dbHelper = new DatabaseHelper(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        rvReservations = findViewById(R.id.rv_reservations);
        tvEmpty = findViewById(R.id.tv_empty);
        chipGroup = findViewById(R.id.chip_group_status);
        searchView = findViewById(R.id.search_view);

        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AdminReservationAdapter(this, displayedReservations, new AdminReservationAdapter.OnActionClickListener() {
            @Override
            public void onItemClick(Reservation reservation) {
                Intent intent = new Intent(ManageReservationsActivity.this, ReservationDetailAdminActivity.class);
                intent.putExtra("reservation_id", reservation.getId());
                startActivity(intent);
            }

            @Override
            public void onConfirmClick(Reservation reservation) {
                showConfirmDialog(reservation, "confirmed");
            }

            @Override
            public void onCancelClick(Reservation reservation) {
                showConfirmDialog(reservation, "cancelled");
            }
        });
        rvReservations.setAdapter(adapter);

        chipGroup.setOnCheckedChangeListener((group, checkedId) -> filterReservations());
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterReservations();
                return true;
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        new LoadReservationsTask().execute();
    }

    private void showConfirmDialog(Reservation reservation, String status) {
        String action = status.equals("confirmed") ? "confirm" : "cancel";
        new AlertDialog.Builder(this)
                .setTitle(status.substring(0, 1).toUpperCase() + status.substring(1) + " Reservation?")
                .setMessage("Are you sure you want to " + action + " this reservation for " + reservation.getCustomerName() + "?")
                .setPositiveButton("Yes", (dialog, which) -> new UpdateStatusTask(reservation.getId(), status).execute())
                .setNegativeButton("No", null)
                .show();
    }

    private void filterReservations() {
        int checkedId = chipGroup.getCheckedChipId();
        String filterStatus = "";
        if (checkedId == R.id.chip_pending) filterStatus = "pending";
        else if (checkedId == R.id.chip_confirmed) filterStatus = "confirmed";
        else if (checkedId == R.id.chip_cancelled) filterStatus = "cancelled";

        String query = searchView.getQuery().toString().toLowerCase();

        displayedReservations.clear();
        for (Reservation r : allReservations) {
            boolean statusMatch = filterStatus.isEmpty() || r.getStatus().equalsIgnoreCase(filterStatus);
            boolean queryMatch = query.isEmpty() || 
                                r.getCustomerName().toLowerCase().contains(query) || 
                                r.getEventType().toLowerCase().contains(query);
            
            if (statusMatch && queryMatch) {
                displayedReservations.add(r);
            }
        }

        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(displayedReservations.isEmpty() ? View.VISIBLE : View.GONE);
        rvReservations.setVisibility(displayedReservations.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private class LoadReservationsTask extends AsyncTask<Void, Void, List<Reservation>> {
        @Override
        protected List<Reservation> doInBackground(Void... voids) {
            List<Reservation> list = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(DatabaseHelper.TABLE_RESERVATIONS, null,
                    null, null, null, null, DatabaseHelper.KEY_CREATED_AT + " DESC");

            if (cursor != null && cursor.moveToFirst()) {
                do {
                    list.add(new Reservation(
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
                    ));
                } while (cursor.moveToNext());
                cursor.close();
            }
            return list;
        }

        @Override
        protected void onPostExecute(List<Reservation> list) {
            allReservations.clear();
            allReservations.addAll(list);
            filterReservations();
        }
    }

    private class UpdateStatusTask extends AsyncTask<Void, Void, Boolean> {
        private int id;
        private String status;
        UpdateStatusTask(int id, String status) { this.id = id; this.status = status; }

        @Override
        protected Boolean doInBackground(Void... voids) {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_STATUS, status);
            return db.update(DatabaseHelper.TABLE_RESERVATIONS, values, DatabaseHelper.KEY_ID + "=?", new String[]{String.valueOf(id)}) > 0;
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (success) {
                Toast.makeText(ManageReservationsActivity.this, "Status updated.", Toast.LENGTH_SHORT).show();
                new LoadReservationsTask().execute();
            }
        }
    }
}
