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

public class AssetAdapter extends ArrayAdapter<AssetItem> {

    public interface OnCheckInListener {
        void onCheckInClick(AssetItem item);
    }

    private int mResourceId;
    private OnCheckInListener mListener;

    public AssetAdapter(@NonNull Context context, int resource,
                        @NonNull List<AssetItem> data, OnCheckInListener listener) {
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

        AssetItem item = getItem(position);
        if (item == null) {
            return itemView;
        }

        TextView tvName = itemView.findViewById(R.id.tv_asset_name);
        TextView tvCategory = itemView.findViewById(R.id.tv_asset_category);
        TextView tvBadge = itemView.findViewById(R.id.tv_asset_badge);
        TextView tvCost = itemView.findViewById(R.id.tv_asset_cost);
        TextView tvPrice = itemView.findViewById(R.id.tv_asset_price);
        Button btnCheckIn = itemView.findViewById(R.id.btn_checkin);

        tvName.setText(item.getName());

        int mode = item.getBillingMode();
        if (mode == AssetItem.MODE_BY_USE) {
            // 模式 1：按次打卡
            int count = item.getUseCount();
            tvCategory.setText(item.getCategory() + " · 按次打卡");
            tvBadge.setText("已用 " + count + " 次");
            if (count <= 0) {
                tvCost.setText("暂未使用");
            } else {
                tvCost.setText(String.format("¥%.2f/次", item.getPrice() / count));
            }
            tvPrice.setText(String.format("购入价 ¥%.2f", item.getPrice()));
            btnCheckIn.setVisibility(View.VISIBLE);
            btnCheckIn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (mListener != null) {
                        mListener.onCheckInClick(item);
                    }
                }
            });
        } else if (mode == AssetItem.MODE_SUBSCRIPTION) {
            // 模式 2：周期订阅
            int cycle = item.getCycleDays() > 0 ? item.getCycleDays() : 30;
            long passedDays = (System.currentTimeMillis() - item.getPurchaseDate()) / (24L * 3600L * 1000L);
            if (passedDays < 0) {
                passedDays = 0;
            }
            long remainDays = cycle - (passedDays % cycle);

            tvCategory.setText(item.getCategory() + " · 周期订阅");
            tvBadge.setText("剩 " + remainDays + " 天续费");
            tvCost.setText(String.format("¥%.2f/天", item.getPrice() / cycle));
            tvPrice.setText(String.format("每 %d 天 ¥%.2f", cycle, item.getPrice()));
            btnCheckIn.setVisibility(View.GONE);
        } else {
            // 模式 0：按天摊销（默认）
            long days = (System.currentTimeMillis() - item.getPurchaseDate()) / (24L * 3600L * 1000L) + 1;
            if (days < 1) {
                days = 1;
            }
            tvCategory.setText(item.getCategory() + " · 按天摊销");
            tvBadge.setText("已用 " + days + " 天");
            tvCost.setText(String.format("¥%.2f/天", item.getPrice() / days));
            tvPrice.setText(String.format("购入价 ¥%.2f", item.getPrice()));
            btnCheckIn.setVisibility(View.GONE);
        }

        return itemView;
    }
}
