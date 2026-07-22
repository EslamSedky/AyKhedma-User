package com.aykhedma.model;

public class Review {

    private int id;
    private String reviewerName;
    private String reviewerImg;
    private String content;
    private int rating;
    private String dateTime;

    public Review() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public String getReviewerImg() {
        return reviewerImg;
    }

    public void setReviewerImg(String reviewerImg) {
        this.reviewerImg = reviewerImg;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public String getDateTime() {
        return dateTime;
    }

    public void setDateTime(String dateTime) {
        this.dateTime = dateTime;
    }
}