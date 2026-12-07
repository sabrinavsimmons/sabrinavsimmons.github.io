package com.cs360.inventoryapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

// Displays inventory items in the grid. DiffUtil compares each new list with
// the previous one, so only changed rows are redrawn.
public class InventoryAdapter extends ListAdapter<InventoryItem, InventoryAdapter.ViewHolder> {

    public interface Listener {
        void onItemClick(InventoryItem item);

        void onDeleteClick(InventoryItem item);
    }

    // Rows match by database ID; contents match when name and quantity are equal
    private static final DiffUtil.ItemCallback<InventoryItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<>() {
                @Override
                public boolean areItemsTheSame(@NonNull InventoryItem oldItem,
                                               @NonNull InventoryItem newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull InventoryItem oldItem,
                                                  @NonNull InventoryItem newItem) {
                    return oldItem.getName().equals(newItem.getName())
                            && oldItem.getQuantity() == newItem.getQuantity();
                }
            };

    private final Listener listener;

    public InventoryAdapter(Listener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InventoryItem item = getItem(position);

        holder.textName.setText(item.getName());
        holder.textQuantity.setText(String.valueOf(item.getQuantity()));

        // Normal, low (amber), or out of stock (red)
        StockStatusStyler.apply(holder.itemView.getContext(), holder.textStockStatus,
                holder.textQuantity, item.getQuantity(), R.color.text_primary);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
        holder.buttonDelete.setOnClickListener(v -> listener.onDeleteClick(item));
    }

    // Finds the row showing the item with this ID, or -1 if it is not in the list
    public int positionOf(long itemId) {
        List<InventoryItem> items = getCurrentList();
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == itemId) {
                return i;
            }
        }
        return -1;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textName;
        final TextView textStockStatus;
        final TextView textQuantity;
        final MaterialButton buttonDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textName = itemView.findViewById(R.id.textItemName);
            textStockStatus = itemView.findViewById(R.id.textStockStatus);
            textQuantity = itemView.findViewById(R.id.textItemQuantity);
            buttonDelete = itemView.findViewById(R.id.buttonDeleteItem);
        }
    }
}