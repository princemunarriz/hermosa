package com.hermosas.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.hermosas.app.R;
import com.hermosas.app.models.Reservation;
import com.hermosas.app.utils.DateUtils;
import java.util.List;

public class AdminReservationAdapter extends RecyclerView.Adapter<AdminReservationAdapter.ViewHolder> {

    private Context context;
    private List<Reservation> reservations;
    private OnActionClickListener listener;

    public interface OnActionClickListener {
        void onItemClick(Reservation reservation);
        void onConfirmClick(Reservation reservation);
        void onCancelClick(Reservation reservation);
    }

    public AdminReservationAdapter(Context context, List<Reservation> reservations, OnActionClickListener listener) {
        this.context = context;
        this.reservations = reservations;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_reservation, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Reservation reservation = reservations.get(position);
        holder.tvCustomerName.setText(reservation.getCustomerName());
        holder.tvEventType.setText(reservation.getEventType());
        holder.tvDateTime.setText(DateUtils.formatDate(reservation.getEventDate()) + " • " + DateUtils.formatTime(reservation.getEventTime()));
        
        String status = reservation.getStatus().toUpperCase();
        holder.tvStatus.setText(status);
        
        int statusColor;
        int backgroundDrawable;
        
        switch (reservation.getStatus().toLowerCase()) {
            case "confirmed":
                statusColor = ContextCompat.getColor(context, R.color.brand_success);
                backgroundDrawable = R.drawable.bg_status_confirmed;
                holder.layoutActions.setVisibility(View.GONE);
                break;
            case "cancelled":
                statusColor = ContextCompat.getColor(context, R.color.brand_error);
                backgroundDrawable = R.drawable.bg_status_cancelled;
                holder.layoutActions.setVisibility(View.GONE);
                break;
            case "pending":
            default:
                statusColor = ContextCompat.getColor(context, R.color.brand_primary);
                backgroundDrawable = R.drawable.bg_status_pending;
                holder.layoutActions.setVisibility(View.VISIBLE);
                break;
        }
        
        holder.statusIndicator.setBackgroundColor(statusColor);
        holder.tvStatus.setBackgroundResource(backgroundDrawable);
        
        holder.itemView.setOnClickListener(v -> listener.onItemClick(reservation));
        holder.btnConfirm.setOnClickListener(v -> listener.onConfirmClick(reservation));
        holder.btnCancel.setOnClickListener(v -> listener.onCancelClick(reservation));
    }

    @Override
    public int getItemCount() {
        return reservations.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustomerName, tvEventType, tvStatus, tvDateTime;
        View statusIndicator, layoutActions;
        Button btnConfirm, btnCancel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCustomerName = itemView.findViewById(R.id.tv_customer_name);
            tvEventType = itemView.findViewById(R.id.tv_event_type);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvDateTime = itemView.findViewById(R.id.tv_date_time);
            statusIndicator = itemView.findViewById(R.id.status_indicator);
            layoutActions = itemView.findViewById(R.id.layout_admin_actions);
            btnConfirm = itemView.findViewById(R.id.btn_confirm);
            btnCancel = itemView.findViewById(R.id.btn_cancel);
        }
    }
}