package com.inhatc.busonda;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ETAAdapter extends RecyclerView.Adapter<ETAAdapter.ETAViewHolder> {

    private List<ETA> etaList;

    public ETAAdapter(List<ETA> etaList) {
        this.etaList = etaList;
    }

    @NonNull
    @Override
    public ETAViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_eta, parent, false);
        return new ETAViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ETAViewHolder holder, int position) {
        ETA eta = etaList.get(position);
        holder.txtRouteNo.setText(eta.getRouteNo());
        holder.txtRestStopCount.setText(eta.getRestStopCount());
        holder.txtArrivalEstimateTime.setText(eta.getArrivalEstimateTime());
        holder.txtCongestion.setText(eta.getCongestion());
    }

    @Override
    public int getItemCount() {
        return etaList.size();
    }

    public static class ETAViewHolder extends RecyclerView.ViewHolder {
        TextView txtRouteNo;
        TextView txtRestStopCount;
        TextView txtArrivalEstimateTime;
        TextView txtCongestion;

        public ETAViewHolder(@NonNull View itemView) {
            super(itemView);
            txtRouteNo = itemView.findViewById(R.id.txtRouteNo);
            txtRestStopCount = itemView.findViewById(R.id.txtRestStopCount);
            txtArrivalEstimateTime = itemView.findViewById(R.id.txtArrivalEstimateTime);
            txtCongestion = itemView.findViewById(R.id.txtCongestion);
        }
    }
}