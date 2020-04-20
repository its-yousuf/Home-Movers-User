package com.example.daniyal.fyp_project.adapters;

import android.app.Activity;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.daniyal.fyp_project.R;
import com.example.daniyal.fyp_project.classes.StaticClass;
import com.example.daniyal.fyp_project.models.CargoTypeModel;

import java.util.List;

public class VehicleRVAdapter extends RecyclerView.Adapter<VehicleRVAdapter.Item_Vehicle>{

    private Activity activity;
    private List<CargoTypeModel> cargoTypeModelList;
    private AppCompatImageView vehicleIV;
    private AppCompatTextView totalFareTV, floorFareTV, floorQtyTV, workerFareTV, workerQtyTV;
    public CargoTypeModel chosenVehicle;
    private int index;

    public VehicleRVAdapter(Activity activity, List<CargoTypeModel> cargoTypeModelList, AppCompatImageView vehicleIV, AppCompatTextView totalFareTV, AppCompatTextView floorFareTV, AppCompatTextView floorQtyTV, AppCompatTextView workerFareTV, AppCompatTextView workerQtyTV) {
        this.activity = activity;
        this.cargoTypeModelList = cargoTypeModelList;
        this.vehicleIV = vehicleIV;
        this.totalFareTV = totalFareTV;
        this.floorFareTV = floorFareTV;
        this.floorQtyTV = floorQtyTV;
        this.workerFareTV = workerFareTV;
        this.workerQtyTV = workerQtyTV;
        index = -1;
    }

    @NonNull
    @Override
    public Item_Vehicle onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(activity).inflate(R.layout.item_vehicle, parent, false);
        return new Item_Vehicle(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Item_Vehicle holder, final int position) {
        CargoTypeModel item = cargoTypeModelList.get(position);
        if (item != null) {
            holder.vehicleNameTV.setText(item.getCargoName());
            Double vehicleFare;
            if (StaticClass.totalDistance < 1) {
                vehicleFare = Double.valueOf(item.getCargoBasicFare());

            } else {
                vehicleFare = item.getCargoBasicFare() + (item.getCargoKMFare() * StaticClass.totalDistance);
            }
            holder.vehicleFareTV.setText(vehicleFare.intValue() + " Rs.");
            Glide.with(activity).load(item.getCargoIcon()).placeholder(R.drawable.placeholder).into(holder.vehicleIconIV);
            holder.vehicleLL.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    index = position;
                    notifyDataSetChanged();
                }
            });
            if(index == position){
                holder.vehicleLL.setBackgroundColor(activity.getResources().getColor(R.color.colorRedLight));
                Glide.with(activity).load(item.getCargoImage()).placeholder(R.drawable.placeholder).into(vehicleIV);
                vehicleIV.setVisibility(View.VISIBLE);
                workerFareTV.setVisibility(View.VISIBLE);
                floorFareTV.setVisibility(View.VISIBLE);
                chosenVehicle = item;
                Double totalFare;
                if (StaticClass.totalDistance < 1) {
                    totalFare = Double.valueOf(item.getCargoBasicFare() + item.getCargoFloorFare() + item.getCargoWorkerFare());
                } else {
                    totalFare = item.getCargoBasicFare() + item.getCargoFloorFare() + item.getCargoWorkerFare() + (item.getCargoKMFare() * StaticClass.totalDistance);
                }
                totalFareTV.setText(totalFare.intValue() + " Rs.");
                workerFareTV.setText(item.getCargoWorkerFare() + " Rs./Worker");
                workerQtyTV.setText("1");
                floorFareTV.setText(item.getCargoFloorFare() + " Rs./Floor");
                floorQtyTV.setText("1");
            } else {
                holder.vehicleLL.setBackgroundColor(activity.getResources().getColor(R.color.colorWhite));
            }
        }
    }

    @Override
    public int getItemCount() {
        return cargoTypeModelList.size();
    }

    public class Item_Vehicle extends RecyclerView.ViewHolder {

        private LinearLayout vehicleLL;
        private AppCompatTextView vehicleNameTV, vehicleFareTV;
        private AppCompatImageView vehicleIconIV;

        public Item_Vehicle(@NonNull View itemView) {
            super(itemView);
            vehicleLL = itemView.findViewById(R.id.item_vehicleLL);
            vehicleNameTV= itemView.findViewById(R.id.item_vehicleNameTV);
            vehicleFareTV = itemView.findViewById(R.id.item_vehicleFareTV);
            vehicleIconIV = itemView.findViewById(R.id.item_vehicleIconIV);
        }
    }
}
