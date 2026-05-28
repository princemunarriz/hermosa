package com.hermosas.app.activities.customer;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.navigation.NavigationView;
import com.hermosas.app.R;
import com.hermosas.app.adapters.ReservationAdapter;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.models.Reservation;
import com.hermosas.app.utils.SessionManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class CustomerDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private SessionManager session;
    private DatabaseHelper dbHelper;
    private TextView tvGreeting, tvNoBookings;
    private RecyclerView rvRecentBookings;
    private ReservationAdapter adapter;
    private List<Reservation> reservationList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_dashboard);

        session = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        if (!session.isLoggedIn()) {
            session.logoutUser();
            finish();
            return;
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        View headerView = navigationView.getHeaderView(0);
        TextView navUserName = headerView.findViewById(R.id.nav_user_name);
        TextView navUserEmail = headerView.findViewById(R.id.nav_user_email);

        HashMap<String, String> user = session.getUserDetails();
        String name = user.get(SessionManager.KEY_NAME);
        String email = user.get(SessionManager.KEY_EMAIL);

        navUserName.setText(name);
        navUserEmail.setText(email);

        tvGreeting = findViewById(R.id.tv_greeting);
        tvGreeting.setText("Hello, " + (name != null ? name.split(" ")[0] : "Guest") + "!");

        tvNoBookings = findViewById(R.id.tv_no_bookings);
        rvRecentBookings = findViewById(R.id.rv_recent_bookings);
        rvRecentBookings.setLayoutManager(new LinearLayoutManager(this));
        
        reservationList = new ArrayList<>();
        adapter = new ReservationAdapter(this, reservationList, reservation -> {
            Intent intent = new Intent(CustomerDashboardActivity.this, ReservationDetailActivity.class);
            intent.putExtra("reservation_id", reservation.getId());
            startActivity(intent);
        });
        rvRecentBookings.setAdapter(adapter);

        findViewById(R.id.iv_notifications).setOnClickListener(v -> showNotifications());
        findViewById(R.id.btn_book_now).setOnClickListener(v -> startActivity(new Intent(this, MakeReservationActivity.class)));
        findViewById(R.id.card_new_booking).setOnClickListener(v -> startActivity(new Intent(this, MakeReservationActivity.class)));
        findViewById(R.id.card_my_bookings).setOnClickListener(v -> startActivity(new Intent(this, MyReservationsActivity.class)));
        findViewById(R.id.tv_view_all).setOnClickListener(v -> startActivity(new Intent(this, MyReservationsActivity.class)));
        findViewById(R.id.card_check_dates).setOnClickListener(v -> {
            Intent intent = new Intent(this, MakeReservationActivity.class);
            intent.putExtra("jump_to_date", true);
            startActivity(intent);
        });
        findViewById(R.id.card_profile).setOnClickListener(v -> showProfileDialog());
    }

    private void showNotifications() {
        new AlertDialog.Builder(this)
                .setTitle("Notifications")
                .setMessage("You have no new notifications.")
                .setPositiveButton("OK", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        new LoadRecentBookingsTask().execute();
    }

    private void showProfileDialog() {
        HashMap<String, String> user = session.getUserDetails();
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("My Profile");
        builder.setMessage("Name: " + user.get(SessionManager.KEY_NAME) + "\nEmail: " + user.get(SessionManager.KEY_EMAIL));
        builder.setPositiveButton("Close", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.nav_home) {
            // Already here
        } else if (id == R.id.nav_new_booking) {
            startActivity(new Intent(this, MakeReservationActivity.class));
        } else if (id == R.id.nav_my_bookings) {
            startActivity(new Intent(this, MyReservationsActivity.class));
        } else if (id == R.id.nav_logout) {
            showLogoutConfirmation();
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_msg)
                .setPositiveButton(R.string.yes, (dialog, which) -> session.logoutUser())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private class LoadRecentBookingsTask extends AsyncTask<Void, Void, List<Reservation>> {
        @Override
        protected List<Reservation> doInBackground(Void... voids) {
            List<Reservation> list = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            String userIdStr = session.getUserDetails().get(SessionManager.KEY_USER_ID);
            if (userIdStr == null) return list;
            int userId = Integer.parseInt(userIdStr);

            Cursor cursor = db.query(DatabaseHelper.TABLE_RESERVATIONS, null,
                    DatabaseHelper.KEY_USER_ID + "=?", new String[]{String.valueOf(userId)},
                    null, null, DatabaseHelper.KEY_CREATED_AT + " DESC", "3");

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
            reservationList.clear();
            reservationList.addAll(list);
            adapter.notifyDataSetChanged();

            if (reservationList.isEmpty()) {
                tvNoBookings.setVisibility(View.VISIBLE);
                rvRecentBookings.setVisibility(View.GONE);
            } else {
                tvNoBookings.setVisibility(View.GONE);
                rvRecentBookings.setVisibility(View.VISIBLE);
            }
        }
    }
}