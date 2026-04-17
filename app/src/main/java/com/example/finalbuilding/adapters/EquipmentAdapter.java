package com.example.finalbuilding.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.finalbuilding.R;
import com.example.finalbuilding.models.Equipment;
import java.util.List;

public class EquipmentAdapter extends RecyclerView.Adapter<EquipmentAdapter.ViewHolder> {
    private List<Equipment> equipmentList;
    private OnEquipmentClickListener listener;

    public interface OnEquipmentClickListener {
        void onEquipmentClick(Equipment equipment);
    }

    public EquipmentAdapter(List<Equipment> equipmentList, OnEquipmentClickListener listener) {
        this.equipmentList = equipmentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_equipment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Equipment equipment = equipmentList.get(position);
        holder.tvName.setText(equipment.getName());
        holder.tvStats.setText("Working: " + equipment.getWorkingCount() + " / Total: " + equipment.getTotalCount());
        holder.itemView.setOnClickListener(v -> listener.onEquipmentClick(equipment));
    }

    @Override
    public int getItemCount() {
        return equipmentList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvStats;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvEquipmentName);
            tvStats = itemView.findViewById(R.id.tvEquipmentStats);
        }
    }
}
