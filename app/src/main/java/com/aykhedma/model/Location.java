package com.aykhedma.model;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.annotation.Nullable;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

public class Location implements Parcelable {

    public int id;
    public int active;
    public int parent_id;
    public String name;
    public double lat;
    public double lng;
    public ArrayList<Location> children = new ArrayList<>();

    public Location() {}

    public Location(int id, int parent_id, String name) {
        this.id = id;
        this.parent_id = parent_id;
        this.name = name;
    }

    public Location(int id, int parent_id, String name, double lat, double lng) {
        this.id = id;
        this.parent_id = parent_id;
        this.name = name;
        this.lat = lat;
        this.lng = lng;
    }

    protected Location(Parcel in) {
        id = in.readInt();
        active = in.readInt();
        parent_id = in.readInt();
        name = in.readString();
        lat = in.readDouble();
        lng = in.readDouble();
        children = in.createTypedArrayList(Location.CREATOR);
    }

    public static final Creator<Location> CREATOR = new Creator<Location>() {
        @Override
        public Location createFromParcel(Parcel in) {
            return new Location(in);
        }

        @Override
        public Location[] newArray(int size) {
            return new Location[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
        parcel.writeInt(active);
        parcel.writeInt(parent_id);
        parcel.writeString(name);
        parcel.writeDouble(lat);
        parcel.writeDouble(lng);
        parcel.writeTypedList(children);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;

        if (!(obj instanceof Location)) {
            return false;
        }

        Location location = (Location) obj;

        return location.id == (id);
    }

    @Override
    public int hashCode() {
        return id;
    }

    public static Location parseLocation(JSONObject jsonObject) throws JSONException {
        Location location = new Location();

        location.id = jsonObject.getInt("id");
        location.name = jsonObject.getString("name");
        location.active = jsonObject.getInt("active");

        if (jsonObject.has("lat"))
            location.lat = jsonObject.getDouble("lat");
        if (jsonObject.has("long"))
            location.lng = jsonObject.getDouble("long");

        if (jsonObject.has("parent_id") && !jsonObject.get("parent_id").toString().equals("null"))
            location.parent_id = jsonObject.getInt("parent_id");

        if (jsonObject.has("children")){

            for (int j = 0; j < jsonObject.getJSONArray("children").length(); j++) {
                JSONObject child = jsonObject.getJSONArray("children").getJSONObject(j);
                location.children.add(parseLocation(child));
            }
        }

        return location;
    }
}
