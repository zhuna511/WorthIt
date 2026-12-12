package com.zhuna.worthit;

public class WishlistItem {
    // 状态常量：0 冷静中，1 已拔草省钱，2 已入手转资产
    public static final int STATUS_COOLING = 0;
    public static final int STATUS_SAVED = 1;
    public static final int STATUS_BOUGHT = 2;

    private int id;
    private String name;
    private double price;
    private String category;
    private String note;
    private int expectedDays;
    private int cooldownHours;
    private long createdAt;
    private int status;
    private long decidedAt;

    public WishlistItem() {
        super();
        this.name = "";
        this.category = "数码";
        this.note = "";
        this.expectedDays = 365;
        this.cooldownHours = 48;
        this.createdAt = System.currentTimeMillis();
        this.status = STATUS_COOLING;
        this.decidedAt = 0L;
    }

    public WishlistItem(String name, double price, String category, String note,
                        int expectedDays, int cooldownHours) {
        this();
        this.name = name;
        this.price = price;
        this.category = category;
        this.note = note;
        this.expectedDays = expectedDays > 0 ? expectedDays : 365;
        this.cooldownHours = cooldownHours > 0 ? cooldownHours : 48;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getExpectedDays() {
        return expectedDays;
    }

    public void setExpectedDays(int expectedDays) {
        this.expectedDays = expectedDays;
    }

    public int getCooldownHours() {
        return cooldownHours;
    }

    public void setCooldownHours(int cooldownHours) {
        this.cooldownHours = cooldownHours;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public long getDecidedAt() {
        return decidedAt;
    }

    public void setDecidedAt(long decidedAt) {
        this.decidedAt = decidedAt;
    }
}
