package com.aykhedma.model;

import android.os.Parcel;
import android.os.Parcelable;
import android.util.Log;

import com.aykhedma.helper.Utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import io.realm.RealmObject;
import io.realm.annotations.Ignore;
import io.realm.annotations.PrimaryKey;

public class Store extends RealmObject implements Parcelable {

    @PrimaryKey
    private int id;
    private int vendor;
    private int branch;
    private int active;
    private int type;
    private String name;
    private double lat;
    private double lng;
    private String address;
    private int zone;
    private float deliveryFees;
    private String deliveryHours;
    private String startHours;
    private String endHours;
    private float deliveryTime;
    private int processingTime;
    private int minAmount;
    private String description;
    private int activity;
    private String zones = "";
    private String logo;
    private int stockEnabled;

    @Ignore
    private ArrayList<Category> categories;

    @Ignore
    private ArrayList<Integer> zonesAL = new ArrayList<>();

    // Constructors
    public Store() {
    }

    public Store(String name) {
        this.name = name;
    }


    // Getters & Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public float getDeliveryFees() {
        return deliveryFees;
    }

    public void setDeliveryFees(float deliveryFees) {
        this.deliveryFees = deliveryFees;
    }

    public int getBranch() {
        return branch;
    }

    public void setBranch(int branch) {
        this.branch = branch;
    }

    public int getVendor() {
        return vendor;
    }

    public void setVendor(int vendor) {
        this.vendor = vendor;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getActive() {
        return active;
    }

    public void setActive(int active) {
        this.active = active;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public String getDeliveryHours() {
        return deliveryHours;
    }

    public void setDeliveryHours(String deliveryHours) {
        this.deliveryHours = deliveryHours;
    }

    public String getStartHours() {
        return startHours;
    }

    public void setStartHours(String startHours) {
        this.startHours = startHours;
    }

    public String getEndHours() {
        return endHours;
    }

    public void setEndHours(String endHours) {
        this.endHours = endHours;
    }

    public float getDeliveryTime() {
        return deliveryTime;
    }

    public void setDeliveryTime(float deliveryTime) {
        this.deliveryTime = deliveryTime;
    }

    public int getProcessingTime() {
        return processingTime;
    }

    public void setProcessingTime(int processingTime) {
        this.processingTime = processingTime;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getActivity() {
        return activity;
    }

    public void setActivity(int activity) {
        this.activity = activity;
    }

    public static Creator<Store> getCREATOR() {
        return CREATOR;
    }

    public ArrayList<Category> getCategories() {
        return categories;
    }

    public void setCategories(ArrayList<Category> categories) {
        this.categories = categories;
    }

    public int getZone() {
        return zone;
    }

    public void setZone(int zone) {
        this.zone = zone;
    }

    public String getZones() {
        return zones;
    }

    public void setZones(String zones) {
        this.zones = zones;
        Log.d("zones", zones);
        String[] items = zones.split(",");

        for (int i = 0; i < items.length; i++) {
            try {
                Log.d("zone1", items[i]);
                zonesAL.add(Integer.parseInt(items[i]));
            } catch (NumberFormatException nfe) {
                //NOTE: write something here if you need to recover from formatting errors
            }
            ;
        }
    }

    public ArrayList<Integer> getZonesAL() {
        return zonesAL;
    }

    public void setZonesAL(ArrayList<Integer> zonesAL) {
        this.zonesAL = zonesAL;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public int getMinAmount() {
        return minAmount;
    }

    public void setMinAmount(int minAmount) {
        this.minAmount = minAmount;
    }

    public int getStockEnabled() {
        return stockEnabled;
    }

    public void setStockEnabled(int stockEnabled) {
        this.stockEnabled = stockEnabled;
    }

    // Parcel Implementation
    protected Store(Parcel in) {
        id = in.readInt();
        vendor = in.readInt();
        branch = in.readInt();
        active = in.readInt();
        type = in.readInt();
        name = in.readString();
        lat = in.readDouble();
        lng = in.readDouble();
        address = in.readString();
        deliveryFees = in.readFloat();
        deliveryTime = in.readFloat();
        deliveryHours = in.readString();
        startHours = in.readString();
        endHours = in.readString();
        processingTime = in.readInt();
        description = in.readString();
        activity = in.readInt();
        categories = in.createTypedArrayList(Category.CREATOR);
        zone = in.readInt();
        zones = in.readString();
        setZones(zones);
        logo = in.readString();
        minAmount = in.readInt();
        stockEnabled = in.readInt();
    }

    public static final Creator<Store> CREATOR = new Creator<Store>() {
        @Override
        public Store createFromParcel(Parcel in) {
            return new Store(in);
        }

        @Override
        public Store[] newArray(int size) {
            return new Store[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
        parcel.writeInt(vendor);
        parcel.writeInt(branch);
        parcel.writeInt(active);
        parcel.writeInt(type);
        parcel.writeString(name);
        parcel.writeDouble(lat);
        parcel.writeDouble(lng);
        parcel.writeString(address);
        parcel.writeFloat(deliveryFees);
        parcel.writeFloat(deliveryTime);
        parcel.writeString(deliveryHours);
        parcel.writeString(startHours);
        parcel.writeString(endHours);
        parcel.writeInt(processingTime);
        parcel.writeString(description);
        parcel.writeInt(activity);
        parcel.writeTypedList(categories);
        parcel.writeInt(zone);
        parcel.writeString(zones);
        parcel.writeString(logo);
        parcel.writeInt(minAmount);
        parcel.writeInt(stockEnabled);
    }

    public static Store parseStore(JSONObject storeObj) throws JSONException {

        Store store = new Store();

        store.setId(storeObj.getInt("id"));
        store.setVendor(storeObj.getInt("vendor_id"));
        store.setType(storeObj.getInt("type"));
        store.setName(storeObj.getString("name"));
        store.setAddress(storeObj.getString("address"));

        if (storeObj.has("translations") && storeObj.getJSONArray("translations").length() > 0)
            store.setBranch(storeObj.getJSONArray("translations").getJSONObject(0).getInt("branch_id"));

        if (storeObj.has("min_order_amount") && !storeObj.get("min_order_amount").toString().equals("null")) {
            store.setMinAmount(storeObj.getInt("min_order_amount"));
        }
        if (storeObj.has("logo") && !storeObj.get("logo").toString().equals("null")) {
            store.setLogo(storeObj.getString("logo"));
        }
        if (storeObj.has("lat") && !storeObj.get("lat").toString().equals("null")) {
            store.setLat(storeObj.getDouble("lat"));
        }
        if (storeObj.has("lng") && !storeObj.get("lng").toString().equals("null")) {
            store.setLng(storeObj.getDouble("lng"));
        }
        if (storeObj.has("delivery_sla") && !storeObj.get("delivery_sla").toString().equals("null")) {
            store.setDeliveryTime((float) storeObj.getDouble("delivery_sla"));
        }
        if (storeObj.has("delivery_fee") && !storeObj.get("delivery_fee").toString().equals("null")) {
            store.setDeliveryFees(storeObj.getInt("delivery_fee"));
        }

        if (storeObj.has("start_working_hours") && !storeObj.get("start_working_hours").toString().equals("null")) {

            String startHours = Utils.changeDateFormat(storeObj.getString("start_working_hours"), "HH:mm:ss", "hh:mm a");
            String endHours = "";

            if (storeObj.has("end_working_hours") && !storeObj.get("end_working_hours").toString().equals("null")) {
                endHours = Utils.changeDateFormat(storeObj.getString("end_working_hours"), "HH:mm:ss", "hh:mm a");
            }

            store.setStartHours(startHours);
            store.setEndHours(endHours);
        }

        if (storeObj.has("zones") && !storeObj.get("zones").toString().equals("null")) {

            JSONArray zonesArr = storeObj.getJSONArray("zones");
            StringBuilder zones = new StringBuilder();
            for (int j = 0; j < zonesArr.length(); j++) {
                JSONObject zoneObj = zonesArr.getJSONObject(j);
                zones.append(zoneObj.getInt("id"));
                if (j != zonesArr.length() - 1)
                    zones.append(",");
            }
            store.setZones(zones.toString());
        }

        if (storeObj.has("stock_enabled") && !storeObj.get("stock_enabled").toString().equals("null"))
            store.setStockEnabled(storeObj.getInt("stock_enabled"));

        JSONArray categoriesArr = storeObj.getJSONArray("categories");
        ArrayList<Category> categories = new ArrayList<>();

        for (int j = 0; j < categoriesArr.length(); j++) {

            JSONObject categoryObj = categoriesArr.getJSONObject(j);
            Category category = new Category();

            category.setId(categoryObj.getInt("id"));
            category.setName(categoryObj.getString("name"));

            if (categoryObj.has("image"))
                category.setImg(categoryObj.getString("image"));

            if (categoryObj.getInt("active") == 1)
                categories.add(category);
        }

        store.setCategories(categories);

        return store;
    }
}