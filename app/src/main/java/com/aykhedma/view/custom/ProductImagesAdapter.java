package com.aykhedma.view.custom;

import android.content.Context;
import android.os.Parcelable;
import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.aykhedma.R;
import com.aykhedma.api.API;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class ProductImagesAdapter extends PagerAdapter {

    private ArrayList<String> bannerArrayList;
    private LayoutInflater inflater;

    public ProductImagesAdapter(Context context, ArrayList<String> bannerArrayList) {
        this.bannerArrayList = bannerArrayList;
        inflater = LayoutInflater.from(context);
    }

    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        container.removeView((View) object);
    }

    @Override
    public int getCount() {
        return bannerArrayList.size();
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup view, int position) {
        View imageLayout = inflater.inflate(R.layout.image_for_view_pager, view, false);

        assert imageLayout != null;
        final ImageView imageView = imageLayout
                .findViewById(R.id.image);

        Picasso.get()
                .load(API.SERVER + bannerArrayList.get(position))
                .into(imageView);

        view.addView(imageLayout, 0);

        return imageLayout;
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view.equals(object);
    }

    @Override
    public void restoreState(Parcelable state, ClassLoader loader) {
    }

    @Override
    public Parcelable saveState() {
        return null;
    }

}