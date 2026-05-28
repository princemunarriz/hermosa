package com.hermosas.app.activities.admin;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.appbar.MaterialToolbar;
import com.hermosas.app.R;
import com.hermosas.app.database.DatabaseHelper;
import com.hermosas.app.models.Reservation;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ReportsActivity extends AppCompatActivity {

    private TextView tvTotal, tvConfirmed, tvPending, tvCancelled;
    private LinearLayout layoutChart;
    private RecyclerView rvRecentConfirmed;
    private DatabaseHelper dbHelper;
    private ConfirmedAdapter adapter;
    private List<Reservation> confirmedList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tvTotal = findViewById(R.id.tv_total_bookings);
        tvConfirmed = findViewById(R.id.tv_confirmed_bookings);
        tvPending = findViewById(R.id.tv_pending_bookings);
        tvCancelled = findViewById(R.id.tv_cancelled_bookings);
        layoutChart = findViewById(R.id.layout_chart_container);
        rvRecentConfirmed = findViewById(R.id.rv_recent_confirmed);

        rvRecentConfirmed.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ConfirmedAdapter(confirmedList);
        rvRecentConfirmed.setAdapter(adapter);

        loadReportData();
    }

    private void loadReportData() {
        new LoadReportTask().execute();
    }

    private class LoadReportTask extends AsyncTask<Void, Void, ReportData> {
        @Override
        protected ReportData doInBackground(Void... voids) {
            ReportData data = new ReportData();
            SQLiteDatabase db = dbHelper.getReadableDatabase();

            // Stats
            data.total = getCount(db, null);
            data.confirmed = getCount(db, "confirmed");
            data.pending = getCount(db, "pending");
            data.cancelled = getCount(db, "cancelled");

            // Chart Data (last 6 months)
            data.monthlyData = new ArrayList<>();
            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.MONTH, -5);
            for (int i = 0; i < 6; i++) {
                String monthYear = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.getTime());
                String monthLabel = new SimpleDateFormat("MMM", Locale.getDefault()).format(cal.getTime());
                int count = getMonthlyCount(db, monthYear);
                data.monthlyData.add(new MonthStat(monthLabel, count));
                cal.add(Calendar.MONTH, 1);
            }

            // Recent Confirmed
            data.recentConfirmed = new ArrayList<>();
            Cursor cursor = db.query(DatabaseHelper.TABLE_RESERVATIONS, null,
                    DatabaseHelper.KEY_STATUS + "='confirmed'", null, null, null,
                    DatabaseHelper.KEY_EVENT_DATE + " DESC", "10");
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    data.recentConfirmed.add(new Reservation(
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

            return data;
        }

        private int getCount(SQLiteDatabase db, String status) {
            String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_RESERVATIONS;
            if (status != null) query += " WHERE " + DatabaseHelper.KEY_STATUS + "='" + status + "'";
            Cursor c = db.rawQuery(query, null);
            int count = 0;
            if (c.moveToFirst()) count = c.getInt(0);
            c.close();
            return count;
        }

        private int getMonthlyCount(SQLiteDatabase db, String monthYear) {
            String query = "SELECT COUNT(*) FROM " + DatabaseHelper.TABLE_RESERVATIONS + 
                           " WHERE " + DatabaseHelper.KEY_EVENT_DATE + " LIKE '" + monthYear + "-%'";
            Cursor c = db.rawQuery(query, null);
            int count = 0;
            if (c.moveToFirst()) count = c.getInt(0);
            c.close();
            return count;
        }

        @Override
        protected void onPostExecute(ReportData data) {
            tvTotal.setText(String.valueOf(data.total));
            tvConfirmed.setText(String.valueOf(data.confirmed));
            tvPending.setText(String.valueOf(data.pending));
            tvCancelled.setText(String.valueOf(data.cancelled));

            renderChart(data.monthlyData);

            confirmedList.clear();
            confirmedList.addAll(data.recentConfirmed);
            adapter.notifyDataSetChanged();
        }
    }

    private void renderChart(List<MonthStat> stats) {
        layoutChart.removeAllViews();
        int max = 0;
        for (MonthStat s : stats) if (s.count > max) max = s.count;

        for (MonthStat s : stats) {
            View row = LayoutInflater.from(this).inflate(R.layout.layout_chart_row, layoutChart, false);
            TextView tvMonth = row.findViewById(R.id.tv_month_label);
            View bar = row.findViewById(R.id.view_bar);
            TextView tvCount = row.findViewById(R.id.tv_month_count);

            tvMonth.setText(s.label);
            tvCount.setText(String.valueOf(s.count));

            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) bar.getLayoutParams();
            if (max > 0) {
                params.weight = (float) s.count / max;
            } else {
                params.width = 1; // Minimum width
            }
            bar.setLayoutParams(params);

            layoutChart.addView(row);
        }
    }

    private static class ReportData {
        int total, confirmed, pending, cancelled;
        List<MonthStat> monthlyData;
        List<Reservation> recentConfirmed;
    }

    private static class MonthStat {
        String label;
        int count;
        MonthStat(String label, int count) { this.label = label; this.count = count; }
    }

    private class ConfirmedAdapter extends RecyclerView.Adapter<ConfirmedAdapter.ViewHolder> {
        private List<Reservation> list;
        ConfirmedAdapter(List<Reservation> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_report_confirmed, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Reservation r = list.get(position);
            holder.tvName.setText(r.getCustomerName());
            holder.tvEvent.setText(r.getEventType());
            holder.tvDate.setText(r.getEventDate());
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvEvent, tvDate;
            ViewHolder(View v) {
                super(v);
                tvName = v.findViewById(R.id.tv_report_name);
                tvEvent = v.findViewById(R.id.tv_report_event);
                tvDate = v.findViewById(R.id.tv_report_date);
            }
        }
    }
}
