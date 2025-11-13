package com.example.app;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.RequestViewHolder> {
    private Context context;
    private List<Request> requests;

    public RequestAdapter(Context context, List<Request> requests) {
        this.context = context;
        this.requests = requests;
    }

    @NonNull
    @Override
    public RequestViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_request, parent, false);
        return new RequestViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RequestViewHolder holder, int position) {
        Request request = requests.get(position);
        holder.tv_client_name.setText(request.getClient_name());
        holder.tv_car_model.setText(request.getCar_model());
        holder.tv_phone.setText(request.getPhone());
        holder.tv_description.setText(request.getDescription());
        holder.tv_datetime.setText(request.getDate() + " " + request.getTime());

        if (request.getStatus().equals("completed")) {
            holder.tv_status.setText("Выполнено");
            holder.tv_status.setBackgroundResource(R.drawable.status_completed);
        } else {
            holder.tv_status.setText("В процессе");
            holder.tv_status.setBackgroundResource(R.drawable.status_in_progress);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditRequestActivity.class);
            intent.putExtra("request_id", request.getId());
            context.startActivity(intent);
            if (context instanceof MainActivity) {
                ((MainActivity) context).overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
            }
        });
    }

    @Override
    public int getItemCount() {
        return requests.size();
    }

    public void updateData(List<Request> newRequests) {
        this.requests = newRequests;
        notifyDataSetChanged();
    }

    static class RequestViewHolder extends RecyclerView.ViewHolder {
        TextView tv_client_name, tv_car_model, tv_phone, tv_description, tv_datetime, tv_status;

        public RequestViewHolder(@NonNull View itemView) {
            super(itemView);
            tv_client_name = itemView.findViewById(R.id.tv_client_name);
            tv_car_model = itemView.findViewById(R.id.tv_car_model);
            tv_phone = itemView.findViewById(R.id.tv_phone);
            tv_description = itemView.findViewById(R.id.tv_description);
            tv_datetime = itemView.findViewById(R.id.tv_datetime);
            tv_status = itemView.findViewById(R.id.tv_status);
        }
    }
}
