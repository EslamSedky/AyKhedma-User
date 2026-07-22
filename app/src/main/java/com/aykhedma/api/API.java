package com.aykhedma.api;

public class API {

    public static String CLIENT_SECRET = "Ty29Y3QmD9rM8jxWeZZeM5LtgSVsEt2FCsMjqILm";
    public static String CLIENT_ID = "2";


    public static String SERVER = "https://service.pit-eg.com/";
    private static String API = SERVER + "api/v1/";

    public static String GENERATE_TOKEN = SERVER + "oauth/token";
    public static String LOGIN = GENERATE_TOKEN;
    public static String REGISTER = API + "register";
    private static String PROFILE = API + "user/";
    public static String PROFILE_INFO = PROFILE + "profile";
    public static String PROFILE_IMG = PROFILE + "picture";
    public static String PASSWORD_RESET = API + "password/reset";
    public static String PASSWORD_CHANGE = PROFILE + "password/update";
    public static String SETTINGS = API + "settings";
    public static String SHIPPING_TIMES = API + "time-slots";

    public static String BANNERS = API + "banners";
    public static String ACTIVITIES = API + "activities";
    public static String LOCATIONS = API + "locations";
    public static String CATEGORIES = API + "categories";
    public static String SEARCH_STORES = API + "search/categories";
    public static String SEARCH_PRODUCTS = API + "search/products";
    public static String PRODUCT_INFO = API + "products/";
    public static String FAVORITE_PRODUCT = API + "favourites";

    public static String ADDRESS = PROFILE + "addresses";
    public static String TICKETS = PROFILE + "tickets";
    public static String POINTS = PROFILE + "points";
    public static String DEVICES = PROFILE + "devices";
    public static String CONTACT_US = API + "contact";

    public static String ORDERS = PROFILE + "orders";
    public static String ORDER_CANCEL = API + "orders/";

    public static String PROMO_CODE_VALIDATE = API + "validate/code";


    public static String VENDORS = API + "vendors/";
    public static String BRANCHES = API + "branches/";
    public static String REVIEWS = "/reviews";

    // Realm DB
    public static int DB_VERSION = 1;
    public static String DEVICE_OS = "2"; // Android

    public static double CAIRO_LAT = 30.0594838;
    public static double CAIRO_LNG = 31.2234449;

}
