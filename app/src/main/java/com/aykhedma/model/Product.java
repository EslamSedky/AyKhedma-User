package com.aykhedma.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.aykhedma.helper.Utils;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.util.ArrayList;

import io.realm.RealmObject;
import io.realm.annotations.Ignore;
import io.realm.annotations.PrimaryKey;

public class Product extends RealmObject implements Parcelable {

    @PrimaryKey
    private int id;
    private int branch;
    private String name;
    private String description;
    private String img;
    private float price;
    private float discount;
    private long discountTime;
    private int quantity;
    private int unitId;
    private String unitName;
    private float kilosPerUnit;
    private int stock;

    @Ignore
    private Store store;

    @Ignore
    private ArrayList<String> images = new ArrayList<>();

    @Ignore
    private ArrayList<Product> similarProducts = new ArrayList<>();

    public Product() {}

    public Product(int id, String name) {
        this.id = id;
        this.name = name;
    }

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

    public int getBranch() {
        return branch;
    }

    public void setBranch(int branch) {
        this.branch = branch;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public float getPrice() {
        return price;
    }

    public void setPrice(float price) {
        this.price = price;
    }

    public float getDiscount() {
        return discount;
    }

    public void setDiscount(float discount) {
        this.discount = discount;
    }

    public long getDiscountTime() {
        return discountTime;
    }

    public void setDiscountTime(long discountTime) {
        this.discountTime = discountTime;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImg() {
        return img;
    }

    public void setImg(String img) {
        this.img = img;
    }

    public ArrayList<String> getImages() {
        return images;
    }

    public void setImages(ArrayList<String> images) {
        this.images = images;
    }

    public ArrayList<Product> getSimilarProducts() {
        return similarProducts;
    }

    public void setSimilarProducts(ArrayList<Product> similarProducts) {
        this.similarProducts = similarProducts;
    }

    public Store getStore() {
        return store;
    }

    public void setStore(Store store) {
        this.store = store;
    }

    public int getUnitId() {
        return unitId;
    }

    public void setUnitId(int unitId) {
        this.unitId = unitId;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public float getKilosPerUnit() {
        return kilosPerUnit;
    }

    public void setKilosPerUnit(float kilosPerUnit) {
        this.kilosPerUnit = kilosPerUnit;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public static Creator<Product> getCREATOR() {
        return CREATOR;
    }

    // Parcel Implementation
    protected Product(Parcel in) {
        id = in.readInt();
        branch = in.readInt();
        name = in.readString();
        description = in.readString();
        img = in.readString();
        price = in.readFloat();
        discount = in.readFloat();
        discountTime = in.readLong();
        quantity = in.readInt();
        images = in.createStringArrayList();
        in.readList(similarProducts, Product.class.getClassLoader());
        store = in.readParcelable(Store.class.getClassLoader());
        unitId = in.readInt();
        unitName = in.readString();
        kilosPerUnit = in.readFloat();
        stock = in.readInt();
    }

    public static final Creator<Product> CREATOR = new Creator<Product>() {
        @Override
        public Product createFromParcel(Parcel in) {
            return new Product(in);
        }

        @Override
        public Product[] newArray(int size) {
            return new Product[size];
        }
    };
    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(id);
        parcel.writeInt(branch);
        parcel.writeString(name);
        parcel.writeString(description);
        parcel.writeString(img);
        parcel.writeFloat(price);
        parcel.writeFloat(discount);
        parcel.writeLong(discountTime);
        parcel.writeInt(quantity);
        parcel.writeStringList(images);
        parcel.writeList(similarProducts);
        parcel.writeParcelable(store, 0);
        parcel.writeInt(unitId);
        parcel.writeString(unitName);
        parcel.writeFloat(kilosPerUnit);
        parcel.writeInt(stock);
    }

    public static Product parseProduct(JSONObject productObj) throws JSONException, ParseException {

        Product product = new Product();

        product.setId(productObj.getInt("id"));
        product.setBranch(productObj.getInt("branch_id"));

        if (!productObj.get("product").toString().equals("null")) {
            if (!productObj.getJSONObject("product").get("name").toString().equals("null"))
                product.setName(productObj.getJSONObject("product").getString("name"));

            product.setDescription(productObj.getJSONObject("product").getString("description"));

            if (productObj.getJSONObject("product").has("icon")) {
                product.setImg(productObj.getJSONObject("product").getString("icon"));
            }
            if (productObj.getJSONObject("product").has("images")){

                JSONArray imagesArr = productObj.getJSONObject("product").getJSONArray("images");
                ArrayList<String> images = new ArrayList<>();

                for (int j = 0; j < imagesArr.length(); j++)
                    images.add(imagesArr.getJSONObject(j).getString("image"));

                product.setImages(images);
            }
        }

        if (productObj.has("stock_balance")) {
            product.setStock(productObj.getInt("stock_balance"));
        }

        // Unit
        if (productObj.has("unit_id") && !productObj.get("unit_id").toString().equals("null"))
            product.setUnitId(productObj.getInt("unit_id"));
        if (productObj.has("unit_name") && !productObj.get("unit_name").toString().equals("null"))
            product.setUnitName(productObj.getString("unit_name"));

        // Quantity
        if (productObj.has("pivot") && productObj.getJSONObject("pivot").has("quantity"))
            product.setQuantity(productObj.getJSONObject("pivot").getInt("quantity"));

        product.setPrice(productObj.getInt("price"));

        // Store
        Store store = new Store();
        store.setId(product.getBranch());
        store.setBranch(product.getBranch());
        product.setStore(store);

        if (productObj.has("discount_till") && !productObj.get("discount_till").toString().equals("null")) {
            String discountTill = productObj.getString("discount_till");
            product.setDiscountTime(Utils.dateFormat.parse(discountTill).getTime());

            if (product.getDiscountTime() > System.currentTimeMillis()) {
                if (productObj.has("discount") && !productObj.get("discount").toString().equals("null"))
                    product.setDiscount(productObj.getInt("discount"));
            }
        }

        return product;
    }
}