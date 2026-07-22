package com.aykhedma.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.aykhedma.helper.Utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class Order implements Parcelable {

    private int id;
    private int shipmentId;
    private double totalPrice = 0;
    private String date;
    private String deliveryDate;
    private int statusCode;
    private String status;
    private Store store;
    private Address address;
    private ArrayList<Product> products = new ArrayList<>();
    private int points;
    private String promoCode;
    private ShipmentSlot shipmentSlot;
    private int load;
    private double discount;

    public Order() {}

    public Order(int id, double totalPrice, String date, Store store, Address address, ArrayList<Product> products) {
        this.id = id;
        this.totalPrice = totalPrice;
        this.date = date;
        this.store = store;
        this.address = address;
        this.products = products;
    }

    protected Order(Parcel in) {
        id = in.readInt();
        shipmentId = in.readInt();
        totalPrice = in.readDouble();
        date = in.readString();
        deliveryDate = in.readString();
        statusCode = in.readInt();
        status = in.readString();
        store = in.readParcelable(Store.class.getClassLoader());
        address = in.readParcelable(Address.class.getClassLoader());
        products = in.createTypedArrayList(Product.CREATOR);
        points = in.readInt();
        promoCode = in.readString();
        shipmentSlot = in.readParcelable(ShipmentSlot.class.getClassLoader());
        discount = in.readDouble();
    }

    public static final Creator<Order> CREATOR = new Creator<Order>() {
        @Override
        public Order createFromParcel(Parcel in) {
            return new Order(in);
        }

        @Override
        public Order[] newArray(int size) {
            return new Order[size];
        }
    };

    public static Creator<Order> getCREATOR() {
        return CREATOR;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
        parcel.writeInt(shipmentId);
        parcel.writeDouble(totalPrice);
        parcel.writeString(date);
        parcel.writeString(deliveryDate);
        parcel.writeInt(statusCode);
        parcel.writeString(status);
        parcel.writeParcelable(store, i);
        parcel.writeParcelable(address, i);
        parcel.writeTypedList(products);
        parcel.writeInt(points);
        parcel.writeString(promoCode);
        parcel.writeParcelable(shipmentSlot, i);
        parcel.writeDouble(discount);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getShipmentId() {
        return shipmentId;
    }

    public void setShipmentId(int shipmentId) {
        this.shipmentId = shipmentId;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDeliveryDate() {
        return deliveryDate;
    }

    public void setDeliveryDate(String deliveryDate) {
        this.deliveryDate = deliveryDate;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public ArrayList<Product> getProducts() {
        return products;
    }

    public void setProducts(ArrayList<Product> products) {
        this.products = products;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getPromoCode() {
        return promoCode;
    }

    public void setPromoCode(String promoCode) {
        this.promoCode = promoCode;
    }

    public ShipmentSlot getShipmentSlot() {
        return shipmentSlot;
    }

    public void setShipmentSlot(ShipmentSlot shipmentSlot) {
        this.shipmentSlot = shipmentSlot;
    }

    public int getLoad() {
        return load;
    }

    public void setLoad(int load) {
        this.load = load;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public static Order parseOrder(JSONObject orderObj) throws JSONException, ParseException {

        Order order = new Order();
        order.setId(orderObj.getInt("id"));

        String dateStr = orderObj.getString("created_at");
        Date date = Utils.dateFormat.parse(dateStr);
        order.setDate(Utils.minimizedDateFormat.format(date));

        if (!orderObj.get("expected_delivery_time").toString().equals("null")) {
            String deliveryDateStr = orderObj.getString("expected_delivery_time");
            order.setDeliveryDate(Utils.minimizedDateFormat.format(Utils.dateFormat.parse(deliveryDateStr)));
        }

        if (orderObj.has("total_price")
                && !orderObj.get("total_price").toString().equals("null")) {

            order.setTotalPrice(orderObj.getInt("total_price"));
        }

        if (orderObj.has("final_amount")
                && !orderObj.get("final_amount").toString().equals("null")) {

            order.setDiscount(order.getTotalPrice() - orderObj.getDouble("final_amount"));
        }

        if (orderObj.has("address")) {

            JSONObject addressObj = orderObj.getJSONObject("address");
            Location location = Location.parseLocation(addressObj.getJSONObject("location"));

            Address address = new Address();

            address.setId(addressObj.getInt("id"));
            if (!addressObj.get("apartment").toString().equals("null"))
                address.setApartment(addressObj.getString("apartment"));

            if (!addressObj.get("floor").toString().equals("null"))
                address.setFloor(addressObj.getInt("floor"));

            if (!addressObj.get("building").toString().equals("null"))
                address.setBuilding(addressObj.getString("building"));

            if (!addressObj.get("street").toString().equals("null"))
                address.setStreet(addressObj.getString("street"));

            address.setLocation(location);


            order.setAddress(address);
        }

        if (orderObj.has("branch") && !orderObj.get("branch").toString().equals("null")) {

            JSONObject storeObj = orderObj.getJSONObject("branch");
            Store store = Store.parseStore(storeObj);
            order.setStore(store);
        }

        if (orderObj.has("products")) {
            JSONArray productsArr = orderObj.getJSONArray("products");

            for (int j = 0; j < productsArr.length(); j++) {
                Product product = Product.parseProduct(productsArr.getJSONObject(j));
                product.setStore(order.getStore());
                order.getProducts().add(product);
            }
        }

        order.setStatusCode(orderObj.getInt("status"));
        order.setStatus(orderObj.getString("status_label"));

        return order;
    }

}
