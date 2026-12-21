package com.zhuna.worthit;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;


public class AssetsFragment extends Fragment {

    private static final String[] CATEGORIES = {"数码", "服饰", "学习", "生活", "其他"};
    private static final String[] FILTER_CATEGORIES = {"全部", "数码", "服饰", "学习", "生活", "其他"};
    private static final long ONE_DAY_MS = 24L * 3600L * 1000L;

    private TextView tvTotalSpend;
    private TextView tvTotalDaily;
    private TextView tvAssetCount;
    private EditText etSearch;
    private Spinner spFilterCategory;
    private ListView lvAssets;
    private TextView tvEmpty;
    private Button btnAddAsset;

    private AssetManager assetManager;
    private List<AssetItem> assetList;
    private AssetAdapter adapter;

    private String currentCategory = "全部";
    private String currentKeyword = "";

    public AssetsFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_assets, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvTotalSpend = view.findViewById(R.id.tv_total_spend);
        tvTotalDaily = view.findViewById(R.id.tv_total_daily);
        tvAssetCount = view.findViewById(R.id.tv_asset_count);
        etSearch = view.findViewById(R.id.et_search);
        spFilterCategory = view.findViewById(R.id.sp_filter_category);
        lvAssets = view.findViewById(R.id.lv_assets);
        tvEmpty = view.findViewById(R.id.tv_asset_empty);
        btnAddAsset = view.findViewById(R.id.btn_add_asset);

        assetManager = new AssetManager(requireContext());

        //绑定列表与适配器
        assetList = new ArrayList<>();
        adapter = new AssetAdapter(requireContext(), R.layout.item_asset, assetList,
                new AssetAdapter.OnCheckInListener() {
                    @Override
                    public void onCheckInClick(AssetItem item) {
                        assetManager.incrementUseCount(item.getId());
                        loadData();
                        Toast.makeText(requireContext(), "「" + item.getName() + "」使用次数 +1", Toast.LENGTH_SHORT).show();
                    }
                });
        lvAssets.setAdapter(adapter);

        // 分类筛选下拉框
        ArrayAdapter<String> filterAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                FILTER_CATEGORIES
        );
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFilterCategory.setAdapter(filterAdapter);
        spFilterCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
                currentCategory = FILTER_CATEGORIES[position];
                loadData();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        //搜索框边打字边筛选
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                currentKeyword = s.toString().trim();
                loadData();
            }
        });

        //底部按钮：新增资产/订阅
        btnAddAsset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog(null);
            }
        });

        //长按卡片：编辑/标为不用了/删除
        lvAssets.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View v, int position, long id) {
                AssetItem item = assetList.get(position);
                showLongClickMenu(item);
                return true;
            }
        });

        loadData();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadData();
    }

    // 读取数据、刷新列表和顶部统计
    private void loadData() {
        if (getContext() == null) {
            return;
        }

        //按当前分类和关键词刷新列表
        List<AssetItem> filtered = assetManager.listFiltered(currentCategory, currentKeyword);
        assetList.clear();
        assetList.addAll(filtered);
        adapter.notifyDataSetChanged();

        //顶部汇总卡统计所有“还在用”的资产
        List<AssetItem> allActive = assetManager.listByStatus(AssetItem.STATUS_ACTIVE);
        double totalSpend = 0;
        double totalDaily = 0;
        long now = System.currentTimeMillis();

        for (AssetItem item : allActive) {
            totalSpend += item.getPrice();
            if (item.getBillingMode() == AssetItem.MODE_SUBSCRIPTION) {
                int cycle = item.getCycleDays() > 0 ? item.getCycleDays() : 30;
                totalDaily += item.getPrice() / cycle;
            } else {
                long days = (now - item.getPurchaseDate()) / ONE_DAY_MS + 1;
                if (days < 1) {
                    days = 1;
                }
                totalDaily += item.getPrice() / days;
            }
        }

        tvTotalSpend.setText(String.format("¥%.2f", totalSpend));
        tvTotalDaily.setText(String.format("¥%.2f/天", totalDaily));
        tvAssetCount.setText("当前共 " + allActive.size() + " 件正在使用");

        // 空状态切换
        if (assetList.isEmpty()) {
            lvAssets.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            lvAssets.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }
    }

    // 新增或编辑资产弹窗
    private void showEditDialog(@Nullable final AssetItem editItem) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_asset_edit, null);

        final EditText etName = dialogView.findViewById(R.id.et_asset_name);
        final EditText etPrice = dialogView.findViewById(R.id.et_asset_price);
        final Spinner spCategory = dialogView.findViewById(R.id.sp_asset_category);
        final RadioGroup rgMode = dialogView.findViewById(R.id.rg_billing_mode);
        final LinearLayout layoutUseCount = dialogView.findViewById(R.id.layout_use_count);
        final EditText etUseCount = dialogView.findViewById(R.id.et_use_count);
        final LinearLayout layoutCycleDays = dialogView.findViewById(R.id.layout_cycle_days);
        final EditText etCycleDays = dialogView.findViewById(R.id.et_cycle_days);
        final EditText etDaysAgo = dialogView.findViewById(R.id.et_days_ago);

        // 分类下拉框
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                CATEGORIES
        );
        spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spAdapter);

        // 切换核算方式
        rgMode.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                layoutUseCount.setVisibility(checkedId == R.id.rb_mode_use ? View.VISIBLE : View.GONE);
                layoutCycleDays.setVisibility(checkedId == R.id.rb_mode_sub ? View.VISIBLE : View.GONE);
            }
        });

        //编辑：回显旧数据
        if (editItem != null) {
            etName.setText(editItem.getName());
            etPrice.setText(String.valueOf(editItem.getPrice()));

            for (int i = 0; i < CATEGORIES.length; i++) {
                if (CATEGORIES[i].equals(editItem.getCategory())) {
                    spCategory.setSelection(i);
                    break;
                }
            }

            if (editItem.getBillingMode() == AssetItem.MODE_BY_USE) {
                rgMode.check(R.id.rb_mode_use);
                etUseCount.setText(String.valueOf(editItem.getUseCount()));
            } else if (editItem.getBillingMode() == AssetItem.MODE_SUBSCRIPTION) {
                rgMode.check(R.id.rb_mode_sub);
                etCycleDays.setText(String.valueOf(editItem.getCycleDays()));
            } else {
                rgMode.check(R.id.rb_mode_day);
            }

            long daysAgo = (System.currentTimeMillis() - editItem.getPurchaseDate()) / ONE_DAY_MS;
            if (daysAgo < 0) {
                daysAgo = 0;
            }
            etDaysAgo.setText(String.valueOf(daysAgo));
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(editItem == null ? "添加资产 / 订阅" : "编辑资产")
                .setView(dialogView)
                .setNegativeButton("取消", null)
                .setPositiveButton("保存", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String name = etName.getText().toString().trim();
                        String priceStr = etPrice.getText().toString().trim();

                        if (name.isEmpty() || priceStr.isEmpty()) {
                            Toast.makeText(requireContext(), "请填写名称和价格", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        double price;
                        try {
                            price = Double.parseDouble(priceStr);
                        } catch (NumberFormatException e) {
                            Toast.makeText(requireContext(), "价格格式不对", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        if (price <= 0) {
                            Toast.makeText(requireContext(), "价格要大于 0", Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String category = spCategory.getSelectedItem().toString();

                        int billingMode = AssetItem.MODE_BY_DAY;
                        int checkedId = rgMode.getCheckedRadioButtonId();
                        if (checkedId == R.id.rb_mode_use) {
                            billingMode = AssetItem.MODE_BY_USE;
                        } else if (checkedId == R.id.rb_mode_sub) {
                            billingMode = AssetItem.MODE_SUBSCRIPTION;
                        }

                        int useCount = 0;
                        if (billingMode == AssetItem.MODE_BY_USE) {
                            String useStr = etUseCount.getText().toString().trim();
                            if (!useStr.isEmpty()) {
                                try {
                                    int u = Integer.parseInt(useStr);
                                    if (u >= 0) {
                                        useCount = u;
                                    }
                                } catch (NumberFormatException ignored) {
                                }
                            }
                        }

                        int cycleDays = 0;
                        if (billingMode == AssetItem.MODE_SUBSCRIPTION) {
                            cycleDays = 30;
                            String cycleStr = etCycleDays.getText().toString().trim();
                            if (!cycleStr.isEmpty()) {
                                try {
                                    int c = Integer.parseInt(cycleStr);
                                    if (c > 0) {
                                        cycleDays = c;
                                    }
                                } catch (NumberFormatException ignored) {
                                }
                            }
                        }

                        long daysAgo = 0;
                        String daysAgoStr = etDaysAgo.getText().toString().trim();
                        if (!daysAgoStr.isEmpty()) {
                            try {
                                long d = Long.parseLong(daysAgoStr);
                                if (d >= 0) {
                                    daysAgo = d;
                                }
                            } catch (NumberFormatException ignored) {
                            }
                        }
                        long purchaseDate = System.currentTimeMillis() - daysAgo * ONE_DAY_MS;

                        if (editItem == null) {
                            AssetItem newItem = new AssetItem(
                                    name, price, category, billingMode,
                                    purchaseDate, useCount, cycleDays, ""
                            );
                            assetManager.add(newItem);
                            Toast.makeText(requireContext(), "已加入我的资产", Toast.LENGTH_SHORT).show();
                        } else {
                            editItem.setName(name);
                            editItem.setPrice(price);
                            editItem.setCategory(category);
                            editItem.setBillingMode(billingMode);
                            editItem.setUseCount(useCount);
                            editItem.setCycleDays(cycleDays);
                            editItem.setPurchaseDate(purchaseDate);
                            assetManager.update(editItem);
                            Toast.makeText(requireContext(), "已更新", Toast.LENGTH_SHORT).show();
                        }
                        loadData();
                    }
                })
                .show();
    }

    // 长按卡片菜单
    private void showLongClickMenu(final AssetItem item) {
        String[] options = {"编辑", "闲置", "删除"};
        new AlertDialog.Builder(requireContext())
                .setTitle(item.getName())
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            showEditDialog(item);
                        } else if (which == 1) {
                            confirmRetire(item);
                        } else {
                            confirmDelete(item);
                        }
                    }
                })
                .show();
    }

    // 标为不用了，闲置
    private void confirmRetire(final AssetItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle("闲置了？")
                .setMessage("「" + item.getName() + "将从在用资产中移出，不再计入当前日均成本。")
                .setNegativeButton("取消", null)
                .setPositiveButton("确定", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        assetManager.updateStatus(item.getId(), AssetItem.STATUS_RETIRED);
                        loadData();
                        Toast.makeText(requireContext(), "已标记为闲置", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    // 删除二次确认
    private void confirmDelete(final AssetItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle("删除资产")
                .setMessage("确定要彻底删除「" + item.getName() + "吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        assetManager.delete(item.getId());
                        loadData();
                        Toast.makeText(requireContext(), "已删除", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }
}