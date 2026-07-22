package com.aykhedma.model;

import android.graphics.drawable.Drawable;
import android.os.Parcel;
import android.os.Parcelable;

public class Address implements Parcelable {

    public int id;
    String apartment;
    int floor;
    String building;
    String street;
    Location location;
    boolean inZone;
    double lat;
    double lng;

    private String name;
    private String details;
    private Drawable image;

    public Address() {}

    public Address(int id, String apartment, int floor, String building, String street, Location location){
        this.id = id;
        this.apartment = apartment;
        this.floor = floor;
        this.building = building;
        this.street = street;
        this.location = location;
    }

    public Address(String name, String details, Drawable image) {
        this.name = name;
        this.details = details;
        this.image = image;
    }


    protected Address(Parcel in) {
        id = in.readInt();
        apartment = in.readString();
        floor = in.readInt();
        building = in.readString();
        street = in.readString();
        location = in.readParcelable(Location.class.getClassLoader());
        name = in.readString();
        details = in.readString();
        lat = in.readDouble();
        lng = in.readDouble();
    }

    public static final Creator<Address> CREATOR = new Creator<Address>() {
        @Override
        public Address createFromParcel(Parcel in) {
            return new Address(in);
        }

        @Override
        public Address[] newArray(int size) {
            return new Address[size];
        }
    };

    public String getName() {
        return "شقة " + apartment + " الدور " + floor + " عقار " + building + "\n" + " ش " + street + " - " + location.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDetails() {
        return "شقة " + apartment + " الدور " + floor + " عقار " + building + "\n" + " ش " + street + " - " + location.name;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public Drawable getImage() {
        return image;
    }

    public void setImage(Drawable image) {
        this.image = image;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String  getApartment() {
        return apartment;
    }

    public void setApartment(String apartment) {
        this.apartment = apartment;
    }

    public int getFloor() {
        return floor;
    }

    public void setFloor(int floor) {
        this.floor = floor;
    }

    public String getBuilding() {
        return building;
    }

    public void setBuilding(String building) {
        this.building = building;
    }

    public String getStreet() {
        return street;
    }

    public void setStreet(String street) {
        this.street = street;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public boolean isInZone() {
        return inZone;
    }

    public void setInZone(boolean inZone) {
        this.inZone = inZone;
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

    public static Creator<Address> getCREATOR() {
        return CREATOR;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
        parcel.writeString(apartment);
        parcel.writeInt(floor);
        parcel.writeString(building);
        parcel.writeString(street);
        parcel.writeParcelable(location, i);
        parcel.writeString(name);
        parcel.writeString(details);
        parcel.writeDouble(lat);
        parcel.writeDouble(lng);
    }
}