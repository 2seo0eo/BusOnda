package com.inhatc.busonda;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StopAdapter extends RecyclerView.Adapter<StopAdapter.StopViewHolder> {

    private List<Stop> stopList;
    private Context context;

    public StopAdapter(Context context, List<Stop> stopList) {
        this.context = context;
        this.stopList = stopList;
    }

    @NonNull
    @Override
    public StopViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_stop, parent, false);
        return new StopViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StopViewHolder holder, int position) {
        Stop stop = stopList.get(position);
        holder.stopNameTextView.setText(stop.getStopName());

        // Set up the child RecyclerView
        ETAAdapter etaAdapter = new ETAAdapter(stop.getEtaList());
        holder.childRecyclerView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false));
        holder.childRecyclerView.setAdapter(etaAdapter);
    }

    @Override
    public int getItemCount() {
        return stopList.size();
    }

    public static class StopViewHolder extends RecyclerView.ViewHolder {
        TextView stopNameTextView;
        RecyclerView childRecyclerView;

        public StopViewHolder(@NonNull View itemView) {
            super(itemView);
            stopNameTextView = itemView.findViewById(R.id.txtBstopNm);
            childRecyclerView = itemView.findViewById(R.id.rviewETAInfo);
        }
    }
}

