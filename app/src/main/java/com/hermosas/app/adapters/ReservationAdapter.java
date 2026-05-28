package com.hermosas.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.hermosas.app.R;
import com.hermosas.app.models.Reservation;
import com.hermosas.app.utils.DateUtils;
import java.util.List;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ViewHolder> {

    private Context context;
    private List<Reservation> reservations;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(Reservation reservation);
    }

    public ReservationAdapter(Context context, List<Reservation> reservations, OnItemClickListener listener) {
        this.context = context;
        this.reservations = reservations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_reservation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation reservation = reservations.get(position);
        holder.tvEventType.setText(reservation.getEventType());
        holder.tvCustomerName.setText(reservation.getCustomerName());
        holder.tvDateTime.setText(DateUtils.formatDate(reservation.getEventDate()) + " • " + DateUtils.formatTime(reservation.getEventTime()));
        
        String status = reservation.getStatus().toUpperCase();
        holder.tvStatus.setText(status);
        
        int statusColor;
        int backgroundDrawable;
        
        switch (reservation.getStatus().toLowerCase()) {
            case "confirmed":
                statusColor = ContextCompat.getColor(context, R.color.brand_success);
                backgroundDrawable = R.drawable.bg_status_confirmed;
                break;
            case "cancelled":
                statusColor = ContextCompat.getColor(context, R.color.brand_error);
                backgroundDrawable = R.drawable.bg_status_cancelled;
                break;
            case "pending":
            default:
                statusColor = ContextCompat.getColor(context, R.color.brand_primary);
                backgroundDrawable = R.drawable.bg_status_pending;
                break;
        }
        
        holder.statusIndicator.setBackgroundColor(statusColor);
        holder.tvStatus.setBackgroundResource(backgroundDrawable);
        
        holder.itemView.setOnClickListener(v -> listener.onItemClick(reservation));
    }

    @Override
    public int getItemCount() {
        return reservations.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvEventType, tvStatus, tvDateTime, tvCustomerName;
        View statusIndicator;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvEventType = itemView.findViewById(R.id.tv_event_type);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
        }
    }
}