package com.zhuna.worthit;

public class AssetItem {
    // 计费模式：0 按天摊销，1 按次打卡，2 周期订阅
    public static final int MODE_BY_DAY = 0;
    public static final int MODE_BY_USE = 1;
    public static final int MODE_SUBSCRIPTION = 2;

    // 资产状态：0 还在用，1 不用了
    public static final int STATUS_ACTIVE = 0;
    public static final int STATUS_RETIRED = 1;

    private int id;
    private String name;
    private double price;
    private String category;
    private int billingMode;
    private long purchaseDate;
    private int useCount;
    private int cycleDays;
    private String note;
    private int status;

    public AssetItem() {
        super();
        this.name = "";
        this.category = "数码";
        this.billingMode = MODE_BY_DAY;
        this.purchaseDate = System.currentTimeMillis();
        this.useCount = 0;
        this.cycleDays = 0;
        this.note = "";
        this.status = STATUS_ACTIVE;
    }

    public AssetItem(String name, double price, String category, int billingMode,
                     long purchaseDate, int useCount, int cycleDays, String note) {
        this();
        this.name = name;
        this.price = price;
        this.category = category;
        this.billingMode = billingMode;
        this.purchaseDate = purchaseDate;
        this.useCount = useCount;
        this.cycleDays = cycleDays;
        this.note = note;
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

    public int getBillingMode() {
        return billingMode;
    }

    public void setBillingMode(int billingMode) {
        this.billingMode = billingMode;
    }

    public long getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(long purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public int getUseCount() {
        return useCount;
    }

    public void setUseCount(int useCount) {
        this.useCount = useCount;
    }

    public int getCycleDays() {
        return cycleDays;
    }

    public void setCycleDays(int cycleDays) {
        this.cycleDays = cycleDays;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}
