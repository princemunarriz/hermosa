package com.hermosas.app.activities.admin;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import com.hermosas.app.R;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.utils.SessionManager;

public class AdminDashboardActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private SessionManager session;
    private DatabaseHelper dbHelper;
    private TextView tvTotalCount, tvPendingCount, tvConfirmedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        session = new SessionManager(this);
        dbHelper = new DatabaseHelper(this);

        if (!session.isLoggedIn() || !"admin".equals(session.getUserDetails().get(SessionManager.KEY_ROLE))) {
            session.logoutUser();
            finish();
            return;
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        NavigationView navigationView = findViewById(R.id.nav_view);
        navigationView.setNavigationItemSelectedListener(this);

        tvTotalCount = findViewById(R.id.tv_total_count);
        tvPendingCount = findViewById(R.id.tv_pending_count);
        tvConfirmedCount = findViewById(R.id.tv_confirmed_count);

        findViewById(R.id.iv_notifications).setOnClickListener(v -> showNotifications());
        findViewById(R.id.card_manage_reservations).setOnClickListener(v -> startActivity(new Intent(this, ManageReservationsActivity.class)));
        findViewById(R.id.card_manage_slots).setOnClickListener(v -> startActivity(new Intent(this, ManageSlotsActivity.class)));
        findViewById(R.id.card_reports).setOnClickListener(v -> startActivity(new Intent(this, ReportsActivity.class)));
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
        new LoadStatsTask().execute();
    }

    private void showLogoutConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.logout_confirm_title)
                .setMessage(R.string.logout_confirm_msg)
                .setPositiveButton(R.string.yes, (dialog, which) -> session.logoutUser())
                .setNegativeButton(R.string.no, null)
                .show();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_manage_reservations) {
            startActivity(new Intent(this, ManageReservationsActivity.class));
        } else if (id == R.id.nav_manage_slots) {
            startActivity(new Intent(this, ManageSlotsActivity.class));
        } else if (id == R.id.nav_reports) {
            startActivity(new Intent(this, ReportsActivity.class));
        } else if (id == R.id.nav_logout) {
            showLogoutConfirmation();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private class LoadStatsTask extends AsyncTask<Void, Void, int[]> {
        @Override
        protected int[] doInBackground(Void... voids) {
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            int total = getCount(db, null);
            int pending = getCount(db, "pending");
            int confirmed = getCount(db, "confirmed");
            return new int[]{total, pending, confirmed};
        }

        private int getCount(SQLiteDatabase db, String status) {
            String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_RESERVATIONS;
            if (status != null) {
                query += " WHERE " + DatabaseHelper.KEY_STATUS + " = '" + status + "'";
            }
            Cursor cursor = db.rawQuery(query, null);
            int count = 0;
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
            return count;
        }

        @Override
        protected void onPostExecute(int[] stats) {
            tvTotalCount.setText(String.valueOf(stats[0]));
            tvPendingCount.setText(String.valueOf(stats[1]));
            tvConfirmedCount.setText(String.valueOf(stats[2]));
        }
    }
}