package com.aykhedma.model;

import android.os.Parcel;
import android.os.Parcelable;

import org.json.JSONException;
import org.json.JSONObject;

public class Ticket implements Parcelable {

    private int id;
    private String title;
    private String content;
    private int status;
    private String statusLbl;
    private String date;
    private String assigned;


    public Ticket() {}

    public Ticket(int id, String title, String content, int status, String statusLbl, String date) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.status = status;
        this.statusLbl = statusLbl;
        this.date = date;
    }


    protected Ticket(Parcel in) {
        id = in.readInt();
        title = in.readString();
        content = in.readString();
        status = in.readInt();
        statusLbl = in.readString();
        date = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(title);
        dest.writeString(content);
        dest.writeInt(status);
        dest.writeString(statusLbl);
        dest.writeString(date);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Ticket> CREATOR = new Creator<Ticket>() {
        @Override
        public Ticket createFromParcel(Parcel in) {
            return new Ticket(in);
        }

        @Override
        public Ticket[] newArray(int size) {
            return new Ticket[size];
        }
    };

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public int getStatus() {
        return status;
    }

    public String getDate() {
        return date;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatusLbl() {
        return statusLbl;
    }

    public void setStatusLbl(String statusLbl) {
        this.statusLbl = statusLbl;
    }

    public String getAssigned() {
        return assigned;
    }

    public void setAssigned(String assigned) {
        this.assigned = assigned;
    }

    public static Ticket parseTicket(JSONObject jsonObject) throws JSONException {

        Ticket ticket = new Ticket();
        ticket.setId(jsonObject.getInt("id"));
        ticket.setTitle(jsonObject.getString("title") + "\n" + jsonObject.getString("description"));
        ticket.setStatus(jsonObject.getInt("status"));
        ticket.setStatusLbl(jsonObject.getString("status_label"));
        ticket.setDate(jsonObject.getString("created_at"));

        if (jsonObject.has("replies")
                && !jsonObject.get("replies").toString().equals("null")
                && jsonObject.getJSONArray("replies").length() != 0) {
            ticket.setContent(jsonObject.getJSONArray("replies").getJSONObject(0).getString("description"));
        }

        return ticket;
    }
}