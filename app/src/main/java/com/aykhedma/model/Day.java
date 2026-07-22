package com.aykhedma.model;

import androidx.annotation.Nullable;

public class Day {

    private int index;
    private String name;

    public Day() {}

    public Day(int index, String name) {
        this.index = index;
        this.name = name;
    }

    public Day(String name) {
        this.name = name;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(@Nullable Object obj) {
        if (obj == this) return true;

        if (!(obj instanceof Day)) {
            return false;
        }

        Day day = (Day) obj;

        return day.name.equals(name);
    }

    @Override
    public int hashCode() {
        return index;
    }
}