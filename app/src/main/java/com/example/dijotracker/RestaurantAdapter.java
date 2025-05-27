package com.example.dijotracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Filter;
import android.widget.Filterable;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantAdapter.RestaurantViewHolder> implements Filterable {

    private List<Restaurant> restaurantList;       // current filtered list shown
    private List<Restaurant> fullRestaurantList;   // full original list for filtering
    private OnFilterResultListener filterResultListener;

    public interface OnFilterResultListener {
        void onFilterResult(int size);
    }

    public void setOnFilterResultListener(OnFilterResultListener listener) {
        this.filterResultListener = listener;
    }

    public RestaurantAdapter(List<Restaurant> restaurantList) {
        this.restaurantList = new ArrayList<>(restaurantList);
        this.fullRestaurantList = new ArrayList<>(restaurantList);
    }

    public void updateFullList(List<Restaurant> newFullList) {
        // Update both full and current lists
        fullRestaurantList.clear();
        fullRestaurantList.addAll(newFullList);

        restaurantList.clear();
        restaurantList.addAll(newFullList);

        notifyDataSetChanged();
    }

    public static class RestaurantViewHolder extends RecyclerView.ViewHolder {
        ImageView restaurantImage;
        TextView restaurantName, restaurantDescription, restaurantRating;

        public RestaurantViewHolder(View itemView) {
            super(itemView);
            restaurantImage = itemView.findViewById(R.id.restaurantImage);
            restaurantName = itemView.findViewById(R.id.restaurantName);
            restaurantDescription = itemView.findViewById(R.id.restaurantDescription);
            restaurantRating = itemView.findViewById(R.id.restaurantRating);
        }
    }

    @Override
    public RestaurantViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_restaurants, parent, false);
        return new RestaurantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(RestaurantViewHolder holder, int position) {
        Restaurant restaurant = restaurantList.get(position);
        holder.restaurantName.setText(restaurant.getName());
        holder.restaurantDescription.setText(restaurant.getDescription());
        holder.restaurantRating.setText("Rating: " + restaurant.getRating());
        holder.restaurantImage.setImageResource(restaurant.getImageResourceId());
    }

    @Override
    public int getItemCount() {
        return restaurantList.size();
    }

    @Override
    public Filter getFilter() {
        return restaurantFilter;
    }

    private final Filter restaurantFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<Restaurant> filteredList = new ArrayList<>();

            if (constraint == null || constraint.length() == 0) {
                filteredList.addAll(fullRestaurantList);
            } else {
                String filterPattern = constraint.toString().toLowerCase().trim();
                for (Restaurant restaurant : fullRestaurantList) {
                    if (restaurant.getName().toLowerCase().contains(filterPattern)) {
                        filteredList.add(restaurant);
                    }
                }
            }

            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        @SuppressWarnings("unchecked")
        protected void publishResults(CharSequence constraint, FilterResults results) {
            restaurantList.clear();
            restaurantList.addAll((List<Restaurant>) results.values);
            notifyDataSetChanged();

            if (filterResultListener != null) {
                filterResultListener.onFilterResult(restaurantList.size());
            }
        }
    };

    public int getFilteredListSize() {
        return restaurantList != null ? restaurantList.size() : 0;
    }
}
