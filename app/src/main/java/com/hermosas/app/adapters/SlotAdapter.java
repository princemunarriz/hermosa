package com.hermosas.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.hermosas.app.R;
import com.hermosas.app.models.AvailableSlot;
import com.hermosas.app.utils.DateUtils;
import java.util.List;

public class SlotAdapter extends RecyclerView.Adapter<SlotAdapter.ViewHolder> {

    private Context context;
    private List<AvailableSlot> slots;
    private OnUnblockClickListener listener;

    public interface OnUnblockClickListener {
        void onUnblockClick(AvailableSlot slot);
    }

    public SlotAdapter(Context context, List<AvailableSlot> slots, OnUnblockClickListener listener) {
        this.context = context;
        this.slots = slots;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_slot, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AvailableSlot slot = slots.get(position);
        holder.tvDate.setText(DateUtils.formatDate(slot.getSlotDate()));
        holder.tvNotes.setText(slot.getNotes() != null && !slot.getNotes().isEmpty() ? slot.getNotes() : "No notes provided");
        holder.tvUnblockBtn.setOnClickListener(v -> listener.onUnblockClick(slot));
    }

    @Override
    public int getItemCount() {
        return slots.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvNotes, tvUnblockBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate = itemView.findViewById(R.id.tv_slot_date);
            tvNotes = itemView.findViewById(R.id.tv_slot_notes);
            tvUnblockBtn = itemView.findViewById(R.id.tv_unblock_btn);
        }
    }
}