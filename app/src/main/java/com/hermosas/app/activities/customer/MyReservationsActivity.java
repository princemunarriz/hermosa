package com.hermosas.app.activities.customer;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.ChipGroup;
import com.hermosas.app.R;
import com.hermosas.app.adapters.ReservationAdapter;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.models.Reservation;
import com.hermosas.app.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;

public class MyReservationsActivity extends AppCompatActivity {

    private RecyclerView rvReservations;
    private ReservationAdapter adapter;
    private List<Reservation> allReservations = new ArrayList<>();
    private List<Reservation> displayedReservations = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private LinearLayout layoutEmpty;
    private TextView tvEmptyMsg;
    private ChipGroup chipGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_reservations);

        dbHelper = new DatabaseHelper(this);
        session = new SessionManager(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        rvReservations = findViewById(R.id.rv_reservations);
        layoutEmpty = findViewById(R.id.layout_empty);
        tvEmptyMsg = findViewById(R.id.tv_empty_msg);
        chipGroup = findViewById(R.id.chip_group_status);

        rvReservations.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReservationAdapter(this, displayedReservations, reservation -> {
            Intent intent = new Intent(MyReservationsActivity.this, ReservationDetailActivity.class);
            intent.putExtra("reservation_id", reservation.getId());
            startActivity(intent);
        });
        rvReservations.setAdapter(adapter);

        chipGroup.setOnCheckedChangeListener((group, checkedId) -> filterReservations());
    }

    @Override
    protected void onResume() {
        super.onResume();
        new LoadReservationsTask().execute();
    }

    private void filterReservations() {
        int checkedId = chipGroup.getCheckedChipId();
        String filterStatus = "";
        if (checkedId == R.id.chip_pending) filterStatus = "pending";
        else if (checkedId == R.id.chip_confirmed) filterStatus = "confirmed";
        else if (checkedId == R.id.chip_cancelled) filterStatus = "cancelled";

        displayedReservations.clear();
        if (filterStatus.isEmpty() || checkedId == R.id.chip_all) {
            displayedReservations.addAll(allReservations);
            tvEmptyMsg.setText("No bookings found.");
        } else {
            String finalFilterStatus = filterStatus;
            for (Reservation r : allReservations) {
                if (r.getStatus().equalsIgnoreCase(finalFilterStatus)) {
                    displayedReservations.add(r);
                }
            }
            tvEmptyMsg.setText("No " + filterStatus + " reservations found.");
        }

        adapter.notifyDataSetChanged();
        layoutEmpty.setVisibility(displayedReservations.isEmpty() ? View.VISIBLE : View.GONE);
        rvReservations.setVisibility(displayedReservations.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private class LoadReservationsTask extends AsyncTask<Void, Void, List<Reservation>> {
        @Override
        protected List<Reservation> doInBackground(Void... voids) {
            List<Reservation> list = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String userIdStr = session.getUserDetails().get(SessionManager.KEY_USER_ID);
            if (userIdStr == null) return list;
            
            int userId = Integer.parseInt(userIdStr);

            Cursor cursor = db.query(DatabaseHelper.TABLE_RESERVATIONS, null,
                    DatabaseHelper.KEY_USER_ID + "=?", new String[]{String.valueOf(userId)},
                    null, null, DatabaseHelper.KEY_CREATED_AT + " DESC");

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
}
