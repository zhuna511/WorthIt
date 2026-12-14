package com.zhuna.worthit;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class WishlistAdapter extends ArrayAdapter<WishlistItem> {
    public interface OnActionListener {
        void onSaveClick(WishlistItem item);
        void onBuyClick(WishlistItem item);
    }

    private int mResourceId;
    private OnActionListener mListener;

    public WishlistAdapter(@NonNull Context context, int resource,
                           @NonNull List<WishlistItem> data, OnActionListener listener) {
        super(context, resource, data);
        mResourceId = resource;
        mListener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View itemView = convertView;
        if (itemView == null) {
            itemView = LayoutInflater.from(getContext()).inflate(mResourceId, parent, false);
        }

        WishlistItem item = getItem(position);
        if (item == null) {
            return itemView;
        }

        TextView tvName = itemView.findViewById(R.id.tv_item_name);
        TextView tvCategory = itemView.findViewById(R.id.tv_item_category);
        TextView tvCountdown = itemView.findViewById(R.id.tv_item_countdown);
        TextView tvPrice = itemView.findViewById(R.id.tv_item_price);
        TextView tvDaily = itemView.findViewById(R.id.tv_item_daily);
        Button btnSave = itemView.findViewById(R.id.btn_save);
        Button btnBuy = itemView.findViewById(R.id.btn_buy);

        // 填入信息
        tvName.setText(item.getName());
        tvCategory.setText(item.getCategory());
        tvPrice.setText(String.format( "¥%.2f", item.getPrice()));

        //算预计每天成本
        int days = Math.max(1, item.getExpectedDays());
        double dailyCost = item.getPrice() / days;
        tvDaily.setText(String.format( "预计 ¥%.2f/天", dailyCost));

        //算冷静倒计时
        long endTime = item.getCreatedAt() + item.getCooldownHours() * 3600L * 1000L;
        long remainMs = endTime - System.currentTimeMillis();
        if (remainMs <= 0) {
            tvCountdown.setText("冷静期已满");
        } else {
            long hours = remainMs / (3600L * 1000L);
            long minutes = (remainMs % (3600L * 1000L)) / (60L * 1000L);
            if (hours > 0) {
                tvCountdown.setText("还剩 " + hours + "h");
            } else {
                tvCountdown.setText("还剩 " + Math.max(1, minutes) + "m");
            }
        }

        //绑定“拔草”和“已入手”两个按钮
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mListener != null) {
                    mListener.onSaveClick(item);
                }
            }
        });

        btnBuy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mListener != null) {
                    mListener.onBuyClick(item);
                }
            }
        });

        return itemView;
    }


}
