package com.zhuna.worthit;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;


public class WishlistFragment extends Fragment {

    private static final String[] CATEGORIES = {"数码", "服饰", "学习", "生活", "其他"};

    private TextView tvCoolingCount;
    private TextView tvSavedAmount;
    private TextView tvSavedHint;
    private ListView lvWishlist;
    private TextView tvEmpty;
    private Button btnAddWishlist;

    private WishlistManager wishlistManager;
    private AssetManager assetManager;
    private List<WishlistItem> itemList;
    private WishlistAdapter adapter;

    public WishlistFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wishlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvCoolingCount = view.findViewById(R.id.tv_cooling_count);
        tvSavedAmount = view.findViewById(R.id.tv_saved_amount);
        tvSavedHint = view.findViewById(R.id.tv_saved_hint);
        lvWishlist = view.findViewById(R.id.lv_wishlist);
        tvEmpty = view.findViewById(R.id.tv_empty);
        btnAddWishlist = view.findViewById(R.id.btn_add_wishlist);

        // 初始化数据库管理类
        wishlistManager = new WishlistManager(requireContext());
        assetManager = new AssetManager(requireContext());

        //列表和适配器
        itemList = new ArrayList<>();
        adapter = new WishlistAdapter(requireContext(), R.layout.item_wishlist, itemList,
                new WishlistAdapter.OnActionListener() {
                    @Override
                    public void onSaveClick(WishlistItem item) {
                        confirmSave(item);
                    }

                    @Override
                    public void onBuyClick(WishlistItem item) {
                        showBuyDialog(item);
                    }
                });
        lvWishlist.setAdapter(adapter);


        //新增想买的东西
        btnAddWishlist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEditDialog(null);
            }
        });

        // 长按卡片效果
        lvWishlist.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View v, int position, long id) {
                WishlistItem item = itemList.get(position);
                showLongClickMenu(item);
                return true;
            }
        });

        loadData();
    }

    @Override
    public void onResume() {
        super.onResume();
        // 每次切回这一页时刷新数据和倒计时
        loadData();
    }

    // 从数据库重新读取列表和顶部统计数字
    private void loadData() {
        if (getContext() == null) {
            return;
        }
        List<WishlistItem> coolingList = wishlistManager.listByStatus(WishlistItem.STATUS_COOLING);
        itemList.clear();
        itemList.addAll(coolingList);
        adapter.notifyDataSetChanged();

        // 更新顶部统计文字
        double totalSaved = wishlistManager.getTotalSavedAmount();
        int savedCount = wishlistManager.getSavedCount();
        tvCoolingCount.setText(itemList.size() + " 件");
        tvSavedAmount.setText(String.format("¥%.2f", totalSaved));
        tvSavedHint.setText("已成功拔草 " + savedCount + " 次，给冲动留点时间");

        // 列表为空时显示空提示，否则显示列表
        if (itemList.isEmpty()) {
            lvWishlist.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            lvWishlist.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }
    }

    // 新增或编辑弹窗
    private void showEditDialog(@Nullable final WishlistItem editItem) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_wishlist_edit, null);

        final EditText etName = dialogView.findViewById(R.id.et_name);
        final EditText etPrice = dialogView.findViewById(R.id.et_price);
        final Spinner spCategory = dialogView.findViewById(R.id.sp_category);
        final EditText etDays = dialogView.findViewById(R.id.et_days);
        final RadioGroup rgCooldown = dialogView.findViewById(R.id.rg_cooldown);

        // 给分类下拉框填选项
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                CATEGORIES
        );
        spAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(spAdapter);

        // 如果是编辑已有物品，先把旧数据填回输入框
        if (editItem != null) {
            etName.setText(editItem.getName());
            etPrice.setText(String.valueOf(editItem.getPrice()));
            etDays.setText(String.valueOf(editItem.getExpectedDays()));

            for (int i = 0; i < CATEGORIES.length; i++) {
                if (CATEGORIES[i].equals(editItem.getCategory())) {
                    spCategory.setSelection(i);
                    break;
                }
            }

            if (editItem.getCooldownHours() == 24) {
                rgCooldown.check(R.id.rb_24h);
            } else if (editItem.getCooldownHours() == 72) {
                rgCooldown.check(R.id.rb_72h);
            } else {
                rgCooldown.check(R.id.rb_48h);
            }} else {
            // 新增时，读取看板页里设置的默认冷静时长
            SharedPreferences prefs = requireContext().getSharedPreferences(
                    InsightsFragment.PREFS_NAME, Context.MODE_PRIVATE);
            int defaultHours = prefs.getInt(InsightsFragment.KEY_DEFAULT_COOLDOWN, 48);
            if (defaultHours == 24) {
                rgCooldown.check(R.id.rb_24h);
            } else if (defaultHours == 72) {
                rgCooldown.check(R.id.rb_72h);
            } else {
                rgCooldown.check(R.id.rb_48h);
            }
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(editItem == null ? "记下想买的东西" : "编辑冷静物品")
                .setView(dialogView)
                .setNegativeButton("取消", null)
                .setPositiveButton("保存", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String name = etName.getText().toString().trim();
                        String priceStr = etPrice.getText().toString().trim();
                        String daysStr = etDays.getText().toString().trim();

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

                        int expectedDays = 365;
                        if (!daysStr.isEmpty()) {
                            try {
                                int d = Integer.parseInt(daysStr);
                                if (d > 0) {
                                    expectedDays = d;
                                }
                            } catch (NumberFormatException ignored) {
                            }
                        }

                        int cooldownHours = 48;
                        int checkedId = rgCooldown.getCheckedRadioButtonId();
                        if (checkedId == R.id.rb_24h) {
                            cooldownHours = 24;
                        } else if (checkedId == R.id.rb_72h) {
                            cooldownHours = 72;
                        }

                        String category = spCategory.getSelectedItem().toString();

                        if (editItem == null) {
                            WishlistItem newItem = new WishlistItem(
                                    name, price, category, "", expectedDays, cooldownHours
                            );
                            wishlistManager.add(newItem);
                            Toast.makeText(requireContext(), "已放进冷静箱", Toast.LENGTH_SHORT).show();
                        } else {
                            editItem.setName(name);
                            editItem.setPrice(price);
                            editItem.setCategory(category);
                            editItem.setExpectedDays(expectedDays);
                            editItem.setCooldownHours(cooldownHours);
                            wishlistManager.update(editItem);
                            Toast.makeText(requireContext(), "已更新", Toast.LENGTH_SHORT).show();
                        }
                        loadData();
                    }
                })
                .show();
    }

    // 点“拔草”：弹出确认框
    private void confirmSave(final WishlistItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle("确认拔草？")
                .setMessage("忍住不买「" + item.getName() + "」，本次将省下 "
                        + String.format("¥%.2f", item.getPrice()) + "！")
                .setNegativeButton("再想想", null)
                .setPositiveButton("确定拔草", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        wishlistManager.markAsSaved(item.getId());
                        loadData();
                        Toast.makeText(requireContext(), "太棒了，又省下一笔！", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    // 点“已入手”
    private void showBuyDialog(final WishlistItem item) {
        final String[] modes = {"按天摊销（每天自动摊低成本）", "按次打卡（每次使用手动 +1）", "周期订阅（默认按 30 天续费）"};

        new AlertDialog.Builder(requireContext())
                .setTitle("已入手「" + item.getName() + "」，选一种核算方式")
                .setItems(modes, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        int billingMode = which; // 0=按天，1=按次，2=订阅
                        int cycleDays = (billingMode == AssetItem.MODE_SUBSCRIPTION) ? 30 : 0;

                        AssetItem asset = new AssetItem(
                                item.getName(),
                                item.getPrice(),
                                item.getCategory(),
                                billingMode,
                                System.currentTimeMillis(),
                                0,
                                cycleDays,
                                ""
                        );
                        assetManager.add(asset);
                        wishlistManager.markAsBought(item.getId());
                        loadData();
                        Toast.makeText(requireContext(), "已转入「我的资产」", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("取消", null).show();
    }

    // 长按卡片菜单：编辑或删除
    private void showLongClickMenu(final WishlistItem item) {
        String[] options = {"编辑", "删除"};
        new AlertDialog.Builder(requireContext())
                .setTitle(item.getName())
                .setItems(options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        if (which == 0) {
                            showEditDialog(item);
                        } else {
                            confirmDelete(item);
                        }
                    }
                })
                .show();
    }

    // 删除二次确认
    private void confirmDelete(final WishlistItem item) {
        new AlertDialog.Builder(requireContext())
                .setTitle("删除记录")
                .setMessage("确定要删除「" + item.getName() + "」吗？删除不会计入省钱总额。")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        wishlistManager.delete(item.getId());
                        loadData();
                        Toast.makeText(requireContext(), "已删除", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }
}