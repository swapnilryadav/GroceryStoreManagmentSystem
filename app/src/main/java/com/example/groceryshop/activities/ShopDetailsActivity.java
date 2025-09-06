package com.example.groceryshop.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.groceryshop.R;
import com.example.groceryshop.adapters.AdapterCartItems;
import com.example.groceryshop.adapters.AdapterProductUser;
import com.example.groceryshop.constants;
import com.example.groceryshop.models.ModelCartItem;
import com.example.groceryshop.models.ModelProduct;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

import p32929.androideasysql_library.Column;
import p32929.androideasysql_library.EasyDB;

public class ShopDetailsActivity extends AppCompatActivity implements PaymentResultListener {
    //declare ui views
    private ImageView shopIv;
    private TextView shopNameTv, phoneTv, emailTv, openCloseTv, deliveryFeeTv, addressTv, filteredProductsTv,cartCountTv;
    private ImageButton callBtn, mapBtn, cartBtn, backBtn, filterProductBtn;
    private EditText searchProductEt;
    private RecyclerView productsRv;
    private FirebaseAuth firebaseAuth;
    private ProgressDialog progressDialog;
    private String myLatitude, myLongitude,myPhone;
    private String shopLatitude, shopLongitude, shopName, shopEmail, shopAddress,shopPhone;
    private ArrayList<ModelProduct> productsList;
    private AdapterProductUser adapterProductUser;
    private String shopUid;
    public String deliveryFee;
    private ArrayList<ModelCartItem> cartItemList;
    private AdapterCartItems adapterCartItem;
    private EasyDB easyDB;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_details);
        //init ui views
        shopIv = findViewById(R.id.shopIv);
        shopNameTv = findViewById(R.id.shopNameTv);
        phoneTv = findViewById(R.id.phoneTv);
        emailTv = findViewById(R.id.emailTv);
        openCloseTv = findViewById(R.id.openCloseTv);
        deliveryFeeTv = findViewById(R.id.deliveryFeeTv);
        addressTv = findViewById(R.id.addressTv);
        filteredProductsTv = findViewById(R.id.filteredProductsTv);
        callBtn = findViewById(R.id.callBtn);
        mapBtn = findViewById(R.id.mapBtn);
        cartBtn = findViewById(R.id.cartBtn);
        backBtn =findViewById(R.id.backBtn);
        filterProductBtn = findViewById(R.id. filterProductBtn);
        searchProductEt = findViewById(R.id.searchProductEt);
        productsRv = findViewById(R.id.productsRv);
        cartCountTv = findViewById(R.id.cartCountTv);

        shopUid= getIntent().getStringExtra("shopUid");
        firebaseAuth =  FirebaseAuth.getInstance();
        progressDialog = new ProgressDialog( this);
        progressDialog.setTitle("Please wait");
        progressDialog.setCanceledOnTouchOutside(false);

        Checkout.preload(getApplicationContext());

        // ...



        LoadMyInfo();
        loadShopDetails();
        loadShopProducts();
        easyDB = EasyDB.init(this, "ITEMS_DB")
                .setTableName("ITEMS_TABLE")
                .addColumn(new Column("Item_Id", new String[]{"text", "unique"}))
                .addColumn(new Column("Item_PID", new String[]{"text", "not null"}))
                .addColumn(new Column("Item_Name", new String[]{"text", "not null"}))
                .addColumn(new Column("Item_Price_Each", new String[]{"text", "not null"}))
                .addColumn(new Column("Item_Price", new String[]{"text", "not null"}))
                .addColumn(new Column("Item_Quantity", new String[]{"text", "not null"}))
                .doneTableColumn();
        deleteCartdata();
        cartCount();

        searchProductEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                try {
                    adapterProductUser.getFilter().filter(s);
                }
                catch (Exception e) {
                    e.printStackTrace();

                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        backBtn.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                //go previous activity
                onBackPressed();
            }
        });

        cartBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCartDialog();
            }
        });
        callBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialPhone();
            }
        });
        mapBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openMap();
            }
        });
        filterProductBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder = new AlertDialog.Builder(ShopDetailsActivity.this);
                builder.setTitle("Choose Category:")
                        .setItems(constants.ProductCategories1, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String selected = constants.ProductCategories1 [which];
                                filteredProductsTv.setText (selected);
                                if (selected.equals("ALL")){
                                    //load all
                                    loadShopProducts();
                                }
                                else {
                                    //load filtered
                                    adapterProductUser.getFilter().filter(selected);
                                }
                            }
                        }).show();
            }
        });


    }

    private void deleteCartdata() {

        easyDB.deleteAllDataFromTable();
    }
    public void cartCount() {
        //keep it public so we can access in adapter
        //get cart count
        int count = easyDB.getAllData().getCount();
        if (count <= 0) {
            //no item in cart, hide cart count textview
            cartCountTv.setVisibility(View.GONE);
        } else {
            //have items in cart, show cart count textview
            cartCountTv.setVisibility(View.VISIBLE);
            cartCountTv.setText("" + count);//cncatenate wit
        }
    }
    public double allTotalPrice = 0.00;
    //need to access these views in adapter so making pucblic
    public TextView sTotalTv, dFeeTv, allTotalPriceTv, promoDescriptionTv, discountTv;
    public EditText promoCodeEt;
    public Button applyBtn;
    private void showCartDialog() {

        cartItemList = new ArrayList<>();
        //inflate cart layout
        View view = LayoutInflater. from(this). inflate (R.layout.dialog_cart,  null);
        //init views
        TextView shopNameTv = view. findViewById(R.id.shopNameTv);
        RecyclerView cartItemsRv = view. findViewById(R.id.cartItemsRv);
        sTotalTv = view. findViewById(R.id.sTotalTv);
        dFeeTv = view. findViewById(R.id.dFeeTv);
        allTotalPriceTv = view. findViewById(R.id. totalTv);
        Button checkoutBtn = view. findViewById(R.id.checkoutBtn);
        promoCodeEt = view.findViewById(R.id.promoCodeEt);
        promoDescriptionTv = view.findViewById(R.id.promoDescriptionTv);
        discountTv = view.findViewById(R.id.discountTv);
        FloatingActionButton validateBtn = view.findViewById(R.id.validateBtn);
        applyBtn = view.findViewById(R.id.applyBtn);


        if (isPromoCodeApplied){
            //applied
            promoDescriptionTv.setVisibility (View.VISIBLE);
            applyBtn.setVisibility (View.VISIBLE);
            applyBtn.setText("Applied");
            promoCodeEt.setText (promoCode);
            promoDescriptionTv.setText (promoDescription);
        }
        else {
            //not applied
            promoDescriptionTv.setVisibility(View.GONE);
            applyBtn.setVisibility(View.GONE);
            applyBtn.setText("Apply");
        }
        AlertDialog.Builder builder = new AlertDialog. Builder( this);
//set view to dialog
        builder.setView(view);
        shopNameTv.setText (shopName);
        EasyDB easyDB = EasyDB.init(this, "ITEMS_DB")
                .setTableName("ITEMS_TABLE")
                .addColumn(new Column("Item_Id", new String[]{"text", "unique"}))
                .addColumn(new Column("Item_PID", new String[]{"text", "not null"}))
                .addColumn(new Column("Item_Name", new String[]{"text", "not null"}))
                .addColumn(new Column("Item_Price_Each", new String[]{"text", "not null"}))
                .addColumn(new Column("Item_Price", new String[]{"text", "not null"}))
                .addColumn(new Column("Item_Quantity", new String[]{"text", "not null"}))
                .doneTableColumn();
        Cursor res = easyDB.getAllData();
        while (res.moveToNext()){
            String id= res.getString(  1);
            String pId= res.getString(  2);
            String name =res.getString(  3);
            String price =res.getString(  4);
            String cost = res.getString(  5);
            String quantity = res.getString(  6);
            allTotalPrice = allTotalPrice + Double.parseDouble (cost.replace("Rs",""));
            ModelCartItem modelCartItem= new ModelCartItem(
                    ""+id,
                    ""+pId,
                    ""+name,
                    ""+price,
                    ""+cost,
                    ""+quantity

            );
            cartItemList.add(modelCartItem);

        }
//setup adapter
        adapterCartItem = new AdapterCartItems(  this, cartItemList);
//set to recyclerview
        cartItemsRv.setAdapter(adapterCartItem);
        if (isPromoCodeApplied) {
            priceWithDiscount ();
        }
        else {
            priceWithoutDiscount ();
        }

        AlertDialog dialog = builder.create();
        dialog.show();
//rese total price on dialog dismiss
        dialog.setOnCancelListener(new
                                           DialogInterface.OnCancelListener() {
                                               @Override
                                               public void onCancel(DialogInterface dialog) {
                                                   allTotalPrice = 0.00;
                                               }

                                           });
        checkoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //first validate delivery address


                if (myLatitude.equals("") || myLatitude.equals("null") || myLongitude.equals("") || myLongitude.equals(null)) {
                    Toast.makeText(ShopDetailsActivity.this, "Please enter your address in you profile before placing order...", Toast.LENGTH_SHORT).show();
                    return; //don't proced further
                }
                if (myPhone.equals("") || myPhone.equals("null")) {
                    Toast.makeText(ShopDetailsActivity.this, "Please enter your Phone Number in you profile before placing order...", Toast.LENGTH_SHORT).show();
                    return; //don't procede further
                }
                if (cartItemList.size() == 0) {
                    //cart list is empty
                    Toast.makeText(ShopDetailsActivity.this, "No item in cart", Toast.LENGTH_SHORT).show();
                    return; //don't proceed further
                }
                startPayment();

            }
        });

        validateBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                String promotionCode = promoCodeEt.getText().toString().trim();
                if (TextUtils.isEmpty(promotionCode)) {
                    Toast.makeText(ShopDetailsActivity.this, "Please enter promo code...", Toast.LENGTH_SHORT).show();
                } else {
                    checkCodeAvailability(promotionCode);
                }
            }
        });

        applyBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isPromoCodeApplied = true;
                applyBtn.setText("Applied");
                priceWithDiscount();
            }
        });

    }

    private void startPayment() {
        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_abqmcCiN1Ps8oe");

        checkout.setImage (R.drawable.shop);


        final Activity activity = this;
        String timestamp = ""+System.currentTimeMillis();
        String cost = allTotalPriceTv.getText().toString().trim().replace(  "Rs", "");
        Float cost1 = Float.parseFloat(cost);
        cost1 = cost1 *10;
        String cost2 = cost1.toString().replace(".","");
        int amount = Math.round(Float.parseFloat(cost2));
        Log.d("money", cost2);
        try {
            JSONObject options = new JSONObject();

            options.put("name", "Organic Grocery");
            options.put("description", "Reference No. #123456");
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.jpg");

            options.put("theme.color", "#3399cc");
            options.put("currency", "INR");
            options.put("amount", amount);//pass amount in currency subunits
            options.put("prefill.email", "random.random@example.com");
            options.put("prefill.contact","7021317623");
            JSONObject retryObj = new JSONObject();
            retryObj.put("enabled", true);
            retryObj.put("max_count", 4);
            options.put("retry", retryObj);

            checkout.open(activity, options);

        } catch(Exception e) {
            Log.e("TAG", "Error in starting Razorpay Checkout", e);
        }
    }

    private void openMap() {
        //saddr means soruce address
        //daddr means destination address

        String address = "https://maps.google.com/maps?saddr=" + myLatitude + myLongitude + "&daddr=" + shopLatitude + "," + shopLongitude;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(address));
        startActivity(intent);
    }

    private void dialPhone() {
        startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel: " + Uri.encode(shopPhone))));
        Toast.makeText(this, "" + shopPhone, Toast.LENGTH_SHORT).show();
    }

    private void loadShopProducts() {
        productsList = new ArrayList();
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference( "Users");
        reference.child(shopUid).child("Products")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange (@NonNull DataSnapshot dataSnapshot) {
                        //clear list before adding items
                        productsList.clear();
                        for (DataSnapshot ds: dataSnapshot.getChildren()) {
                            String productId = ds.child("productId").getValue().toString();
                            String productCategory
                                    = ""+ds.child("product Category").getValue();
                            String productDescription = ds.child("productDescription").getValue().toString();
                            String productTitle =ds.child("productTitle").getValue().toString();
                            String productQuantity = ds.child("productQuantity").getValue().toString();
                            String productIcon = ds.child("productIcon").getValue().toString();
                            String originalPrice = ds.child("originalPrice").getValue().toString();
                            String discountPrice = ds.child("discountPrice").getValue().toString();
                            String discountNote = ds.child("discountNote").getValue().toString();
                            String discountAvailable = ds.child("discount Available").getValue().toString();
                            String timeStamp = ds.child("timestamp").getValue().toString();
                            String uid = ds.child("uid").getValue().toString();

                            ModelProduct modelProduct= new ModelProduct(productId,productDescription, productCategory,productTitle,productQuantity,productIcon,originalPrice,
                                    discountPrice,discountNote,discountAvailable,timeStamp,uid);
                            productsList.add (modelProduct);
                        }
                        //setup adapter
                        adapterProductUser = new AdapterProductUser(  ShopDetailsActivity. this, productsList);
                        //set adapter
                        productsRv.setAdapter (adapterProductUser);
                    }
                    @Override
                    public void onCancelled (@NonNull DatabaseError databaseError) {
                    }
                });
    }

    private void loadShopDetails() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference ( "Users");
        ref.child(shopUid).addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                //get shop data
                String name = "" + dataSnapshot.child("name").getValue();
                shopName = "" + dataSnapshot.child("shopName").getValue();
                shopEmail = "" + dataSnapshot.child("email").getValue();
                shopPhone = "" + dataSnapshot.child("phone").getValue();
                shopAddress = "" + dataSnapshot.child("address").getValue();
                shopLatitude = "" + dataSnapshot.child("latitude").getValue();
                shopLongitude = "" + dataSnapshot.child("longitude").getValue();
                deliveryFee = "" + dataSnapshot.child("deliveryFee").getValue();
                String profileImage = "" + dataSnapshot.child("profileImage").getValue();
                String shopOpen = "" + dataSnapshot.child("shopOpen").getValue();
                //set data
                shopNameTv.setText(shopName);
                emailTv.setText(shopEmail);
                deliveryFeeTv.setText("Delivery Fee: Rs "+deliveryFee);
                addressTv.setText(shopAddress);
                phoneTv.setText(shopPhone);

                try {
                    Picasso.get().load(profileImage).into(shopIv);
                } catch (Exception e) {
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void LoadMyInfo() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users");
        ref.orderByChild("uid").equalTo(firebaseAuth.getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot ds : dataSnapshot.getChildren()) {
                            String name = "" + ds.child("name").getValue();
                            String email = "" + ds.child("email").getValue();
                            myPhone = "" + ds.child("phone").getValue();
                            String profileImage = "" + ds.child("profileImage").getValue();
                            String accountType = "" + ds.child("accountType").getValue();
                            String city = "" + ds.child("city").getValue();
                            myLatitude = ""+ds.child("latitude").getValue();
                            myLongitude= ""+ds.child("longitude").getValue();

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }

    private void priceWithDiscount() {
        discountTv.setText("Rs" + promoPrice);
        dFeeTv.setText("Rs" + deliveryFee);
        sTotalTv.setText("Rs" + String.format("%.2f", allTotalPrice));
        allTotalPriceTv.setText("Rs" + (allTotalPrice + Double.parseDouble(deliveryFee.replace("$", "")) - Double.parseDouble(promoPrice)));
    }
    private void priceWithoutDiscount() {
        discountTv.setText("$0");
        dFeeTv.setText("Rs" + deliveryFee);
        sTotalTv.setText("Rs" + String.format("%.2f", allTotalPrice));
        allTotalPriceTv.setText("Rs" + (allTotalPrice + Double.parseDouble(deliveryFee.replace(
                "Rs", ""))));

    }

    public boolean isPromoCodeApplied = false;
    public String promoId, promoTimestamp, promoCode, promoDescription, promoExpDate, promoMinimumOrderPrice, promoPrice;
    private void checkCodeAvailability (String promotionCode) {
        //progress bar
        final ProgressDialog progressDialog = new ProgressDialog(  this);
        progressDialog.setTitle("Please wait");
        progressDialog.setMessage("Checking Promo Code...");
        progressDialog.setCanceledOnTouchOutside(false);
        //promo is not applied yet
        isPromoCodeApplied = false;
        applyBtn.setText("Apply");
        priceWithoutDiscount ();
        //check promo code availability
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference(  "Users");
        ref.child(shopUid).child("Promotions").orderByChild("promoCode").equalTo(promotionCode)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange (@NonNull DataSnapshot snapshot) {
                        //check if promo code exists
                        if (snapshot.exists()) {
                            //promo code exists
                            progressDialog.dismiss();
                            for (DataSnapshot ds : snapshot.getChildren()) {
                                promoId = ""+ds.child("id").getValue();
                                promoTimestamp = ""+ds.child("timestamp").getValue();
                                promoCode = ""+ds.child("promoCode").getValue();
                                promoDescription = ""+ds.child("description").getValue();
                                promoExpDate = ""+ds.child("expireDate").getValue();
                                promoMinimumOrderPrice = ""+ds.child("minimumOrderPrice").getValue();
                                promoPrice = ""+ds.child("promoPrice").getValue();
                                //now check if code is expired or not
                                checkCodeExpireDate();
                            }
                        }
                        else {
                            //entered promo code doesn't exists
                            progressDialog.dismiss();
                            Toast.makeText(  ShopDetailsActivity. this,  "Invalid promo code", Toast.LENGTH_SHORT).show();
                            applyBtn.setVisibility (View. GONE);
                            promoDescriptionTv.setVisibility (View. GONE);
                            promoDescriptionTv.setText("");
                        }
                    }
                    @Override
                    public void onCancelled (@NonNull DatabaseError error) {
                    }
                });
    }

    private void checkCodeExpireDate() {
        //Get current date
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar. YEAR);
        int month = calendar.get (Calendar.MONTH) + 1;//it starts from e instead of 1 thats why did +1
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        //concatenate date
        String todayDate = day +"/"+ month +"/"+ year; //e.g. 11/07/2020
        /*----Check for expiry*/
        try {
            SimpleDateFormat sdformat = new SimpleDateFormat("dd/MM/yyyy");
            Date currentDate = sdformat.parse(todayDate);
            Date expireDate = sdformat.parse(promoExpDate);
            //compare dates
            if (expireDate.compareTo(currentDate) > 0) {
                //date 1 occurs after date 2 (i.e. not expire date)
                checkMinimumOrderPrice();
            } else if (expireDate.compareTo(currentDate) < 0) {
                //date 1 occurs before date 2 (1.e. not expired)
                Toast.makeText(this, "The promotion code is expired on " + promoExpDate, Toast.LENGTH_SHORT).show();
                applyBtn.setVisibility(View.GONE);

                promoDescriptionTv.setVisibility(View.GONE);
                promoDescriptionTv.setText("");
            } else if (expireDate.compareTo(currentDate) == 0) {
                //both dates are equal (i.e. not expire date)
                checkMinimumOrderPrice();
            }
        }
        catch(Exception e){
            //if anything goes wrong causing exception while comparing current date and expiry date
            Toast.makeText(this, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
            applyBtn.setVisibility(View.GONE);

            promoDescriptionTv.setVisibility(View.GONE);
            promoDescriptionTv.setText("");
        }
    }

    private void checkMinimumOrderPrice() {
        if (Double.parseDouble(String.format("%.2f", allTotalPrice)) < Double.parseDouble (promoMinimumOrderPrice)) {
            //current order price is less then minimum order price required by promo code, so don't allow to apply
            Toast.makeText(this, "This code is valid for order with minimum amount: $" + promoMinimumOrderPrice, Toast.LENGTH_SHORT).show();
            applyBtn.setVisibility(View.GONE);

            promoDescriptionTv.setVisibility(View.GONE);
            promoDescriptionTv.setText("");
        }
        else{
            //current order price is equal to or greater than minimum order price required by promo code, allow to apply code
            applyBtn.setVisibility(View.VISIBLE);
            promoDescriptionTv.setVisibility(View.VISIBLE);
            promoDescriptionTv.setText(promoDescription);
        }
    }
    private void submitOrder() {
        progressDialog.setMessage("Placing order...");
        progressDialog.show();
//for order id and order time
        String timestamp = ""+System.currentTimeMillis();
        String cost = allTotalPriceTv.getText().toString().trim().replace(  "Rs", ""); //remove $ if contains
//setup oder data
        HashMap<String, String> hashMap = new HashMap();
        hashMap.put("orderId", ""+timestamp);
        hashMap.put("orderTime", ""+timestamp);
        hashMap.put("orderStatus", "In Progress"); //In Progress/Completed/Cancelled
        hashMap.put("orderCost", ""+cost);
        hashMap.put("orderBy", ""+firebaseAuth.getUid());
        hashMap.put("orderTo", ""+shopUid);
        hashMap.put("latitude", ""+myLatitude);
        hashMap.put("longitude", ""+myLongitude);
        hashMap.put("deliveryFee",""+deliveryFee);
        if (isPromoCodeApplied) {
            //promo applied
            hashMap.put("discount", ""+promoPrice);
        }
        else {
            //promo not applied, include price 0
            hashMap.put("discount", "0"); //include
        }
//add to db
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference( "Users").child (shopUid).child("Orders");
        ref.child(timestamp).setValue(hashMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess (Void avoid) {
                        for (int i = 0; i < cartItemList.size(); i++) {
                            String pId = cartItemList.get(i).getpId();
                            String id = cartItemList.get(i).getId();
                            String cost = cartItemList.get(i).getCost();
                            String name = cartItemList.get(i).getName();
                            String price = cartItemList.get(i).getPrice();
                            String quantity = cartItemList.get(i).getQuantity();
                            HashMap<String, String> hashMap1 = new HashMap<>();
                            hashMap1.put("pId", pId);
                            hashMap1.put("name", name);
                            hashMap1.put("cost", cost);
                            hashMap1.put("price", price);
                            hashMap1.put("quantity", quantity);
                            ref.child(timestamp).child("Items").child(pId).setValue(hashMap1);
                        }
                        progressDialog.dismiss();
                        Toast.makeText(ShopDetailsActivity.this, "Order Placed Successfully...", Toast.LENGTH_SHORT).show();
                        Intent intent= new Intent(ShopDetailsActivity.this, OrderDetailsUserActivity.class);
                        intent.putExtra("orderTo", shopUid);
                        intent.putExtra("orderId", timestamp);
                        startActivity (intent);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure (@NonNull Exception e) {
                        progressDialog.dismiss();
                        Toast.makeText(ShopDetailsActivity.this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onPaymentSuccess(String s) {
        submitOrder();
    }

    @Override
    public void onPaymentError(int i, String s) {
        Log.d( "ONERROR","onPaymentError: "+s);
    }
}

