package com.aykhedma.model;

import android.os.Parcel;
import android.os.Parcelable;

public class ShipmentSlot implements Parcelable {

    private int id;
    private String title;
    private String fromTime;
    private String toTime;
    private int capacity;
    private int load;
    private String address;
    private int addressId;

    public ShipmentSlot() {}

    protected ShipmentSlot(Parcel in) {
        id = in.readInt();
        title = in.readString();
        fromTime = in.readString();
        toTime = in.readString();
        capacity = in.readInt();
        load = in.readInt();
        address = in.readString();
        addressId = in.readInt();
    }

    public static final Creator<ShipmentSlot> CREATOR = new Creator<ShipmentSlot>() {
        @Override
        public ShipmentSlot createFromParcel(Parcel in) {
            return new ShipmentSlot(in);
        }

        @Override
        public ShipmentSlot[] newArray(int size) {
            return new ShipmentSlot[size];
        }
    };

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getFromTime() {
        return fromTime;
    }

    public void setFromTime(String fromTime) {
        this.fromTime = fromTime;
    }

    public String getToTime() {
        return toTime;
    }

    public void setToTime(String toTime) {
        this.toTime = toTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public int getLoad() {
        return load;
    }

    public void setLoad(int load) {
        this.load = load;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getAddressId() {
        return addressId;
    }

    public void setAddressId(int addressId) {
        this.addressId = addressId;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
        parcel.writeString(title);
        parcel.writeString(fromTime);
        parcel.writeString(toTime);
        parcel.writeInt(capacity);
        parcel.writeInt(load);
        parcel.writeString(address);
        parcel.writeInt(addressId);
    }
}
