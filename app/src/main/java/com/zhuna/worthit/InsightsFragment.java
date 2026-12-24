package com.zhuna.worthit;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class InsightsFragment extends Fragment {

    public static final String PREFS_NAME = "worthit_prefs";
    public static final String KEY_DEFAULT_COOLDOWN = "default_cooldown_hours";

    private static final String[] CATEGORIES = {"数码", "服饰", "学习", "生活", "其他"};
    private static final String[] COLOR_DOTS = {"·", "·", "·", "·", "·"};
    private static final long ONE_DAY_MS = 24L * 3600L * 1000L;

    private TextView tvInsightSpend;
    private TextView tvInsightDaily;
    private TextView tvInsightSaved;
    private TextView tvInsightSavedCount;
    private CategoryDonutView donutView;
    private TextView tvChartLegend;
    private TextView tvBestValueList;
    private TextView tvDustWarningList;
    private RadioGroup rgDefaultCooldown;
    private Button btnClearAll;

    private WishlistManager wishlistManager;
    private AssetManager assetManager;
    private SharedPreferences prefs;

    public InsightsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_insights, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvInsightSpend = view.findViewById(R.id.tv_insight_spend);
        tvInsightDaily = view.findViewById(R.id.tv_insight_daily);
        tvInsightSaved = view.findViewById(R.id.tv_insight_saved);
        tvInsightSavedCount = view.findViewById(R.id.tv_insight_saved_count);
        donutView = view.findViewById(R.id.donut_view);
        tvChartLegend = view.findViewById(R.id.tv_chart_legend);
        tvBestValueList = view.findViewById(R.id.tv_best_value_list);
        tvDustWarningList = view.findViewById(R.id.tv_dust_warning_list);
        rgDefaultCooldown = view.findViewById(R.id.rg_default_cooldown);
        btnClearAll = view.findViewById(R.id.btn_clear_all);

        wishlistManager = new WishlistManager(requireContext());
        assetManager = new AssetManager(requireContext());
        prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        // 1. 回显保存过的默认冷静时长
        int savedHours = prefs.getInt(KEY_DEFAULT_COOLDOWN, 48);
        if (savedHours == 24) {
            rgDefaultCooldown.check(R.id.rb_pref_24h);
        } else if (savedHours == 72) {
            rgDefaultCooldown.check(R.id.rb_pref_72h);
        } else {
            rgDefaultCooldown.check(R.id.rb_pref_48h);
        }

        // 2. 切换默认冷静时长时写入 SharedPreferences
        rgDefaultCooldown.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                int hours = 48;
                if (checkedId == R.id.rb_pref_24h) {
                    hours = 24;
                } else if (checkedId == R.id.rb_pref_72h) {
                    hours = 72;
                }
                prefs.edit().putInt(KEY_DEFAULT_COOLDOWN, hours).apply();
                Toast.makeText(requireContext(), "默认冷静时长已设为 " + hours + " 小时", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. 清空全部数据
        btnClearAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmClearAll();
            }
        });

        loadData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        if (getContext() == null) {
            return;
        }

        List<AssetItem> activeList = assetManager.listByStatus(AssetItem.STATUS_ACTIVE);
        final long now = System.currentTimeMillis();

        // 1. 算总投入、综合日均成本、各分类金额
        double totalSpend = 0;
        double totalDaily = 0;
        double[] categorySums = new double[CATEGORIES.length];

        for (AssetItem item : activeList) {
            totalSpend += item.getPrice();
            totalDaily += getDailyCost(item, now);

            int catIndex = findCategoryIndex(item.getCategory());
            categorySums[catIndex] += item.getPrice();
        }

        double totalSaved = wishlistManager.getTotalSavedAmount();
        int savedCount = wishlistManager.getSavedCount();

        tvInsightSpend.setText(String.format("¥%.2f", totalSpend));
        tvInsightDaily.setText(String.format("日均 ¥%.2f", totalDaily));
        tvInsightSaved.setText(String.format("¥%.2f", totalSaved));
        tvInsightSavedCount.setText("已成功拔草 " + savedCount + " 次");

        // 2. 更新圆环图和右边图例
        donutView.setData(categorySums);
        if (totalSpend <= 0) {
            tvChartLegend.setText("暂无资产分类数据");
        } else {
            StringBuilder legend = new StringBuilder();
            for (int i = 0; i < CATEGORIES.length; i++) {
                if (categorySums[i] > 0) {
                    double percent = categorySums[i] / totalSpend * 100.0;
                    if (legend.length() > 0) {
                        legend.append("\n");
                    }
                    legend.append(String.format("%s %s：¥%.0f（%.0f%%）",
                            COLOR_DOTS[i], CATEGORIES[i], categorySums[i], percent));
                }
            }
            tvChartLegend.setText(legend.toString());
        }

        // 3. 最值回票价 TOP 3（按日均成本从低到高排）
        if (activeList.isEmpty()) {
            tvBestValueList.setText("添加资产后自动生成榜单");
        } else {
            List<AssetItem> sorted = new ArrayList<>(activeList);
            Collections.sort(sorted, new Comparator<AssetItem>() {
                @Override
                public int compare(AssetItem a, AssetItem b) {
                    return Double.compare(getDailyCost(a, now), getDailyCost(b, now));
                }
            });

            StringBuilder topText = new StringBuilder();
            int limit = Math.min(3, sorted.size());
            for (int i = 0; i < limit; i++) {
                AssetItem item = sorted.get(i);
                if (i > 0) {
                    topText.append("\n");
                }
                topText.append(String.format("%d. %s — ¥%.2f/天",
                        i + 1, item.getName(), getDailyCost(item, now)));
            }
            tvBestValueList.setText(topText.toString());
        }

        // 4. 吃灰预警（按次使用<=2次，或买了30天以上日均仍>=20元）
        StringBuilder dustText = new StringBuilder();
        for (AssetItem item : activeList) {
            if (item.getBillingMode() == AssetItem.MODE_BY_USE && item.getUseCount() <= 2) {
                if (dustText.length() > 0) {
                    dustText.append("\n");
                }
                dustText.append("· ").append(item.getName())
                        .append("（仅使用 ").append(item.getUseCount()).append(" 次）");
            } else if (item.getBillingMode() == AssetItem.MODE_BY_DAY) {
                long days = (now - item.getPurchaseDate()) / ONE_DAY_MS + 1;
                double daily = getDailyCost(item, now);
                if (days >= 30 && daily >= 20.0) {
                    if (dustText.length() > 0) {
                        dustText.append("\n");
                    }
                    dustText.append("· ").append(item.getName())
                            .append(String.format("（日均 ¥%.2f，多用用更值）", daily));
                }
            }
        }
        if (dustText.length() == 0) {
            tvDustWarningList.setText("太棒了，目前没有吃灰物品~");
        } else {
            tvDustWarningList.setText(dustText.toString());
        }
    }

    // 计算单件资产的日均成本
    private double getDailyCost(AssetItem item, long now) {
        if (item.getBillingMode() == AssetItem.MODE_SUBSCRIPTION) {
            int cycle = item.getCycleDays() > 0 ? item.getCycleDays() : 30;
            return item.getPrice() / cycle;
        }
        long days = (now - item.getPurchaseDate()) / ONE_DAY_MS + 1;
        if (days < 1) {
            days = 1;
        }
        return item.getPrice() / days;
    }

    // 找出分类对应的下标（找不到归到“其他”）
    private int findCategoryIndex(String category) {
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (CATEGORIES[i].equals(category)) {
                return i;
            }
        }
        return CATEGORIES.length - 1;
    }

    private void confirmClearAll() {
        new AlertDialog.Builder(requireContext())
                .setTitle("清空全部数据？")
                .setMessage("确定要清空冷静箱和我的资产里的所有记录吗？清空后无法恢复。")
                .setNegativeButton("取消", null)
                .setPositiveButton("确定清空", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        wishlistManager.deleteAll();
                        assetManager.deleteAll();
                        loadData();
                        Toast.makeText(requireContext(), "已清空全部数据", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}