package com.example.groceryshop.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.app.Dialog;
import android.app.ProgressDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.groceryshop.adapters.AdapterOrderShop;
import com.example.groceryshop.adapters.AdapterProductSeller;
import com.example.groceryshop.models.ModelOrderShop;
import com.example.groceryshop.models.ModelProduct;
import com.example.groceryshop.R;
import com.example.groceryshop.constants;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;
import java.util.HashMap;

public class MainSellerActivity extends AppCompatActivity {

    private TextView nameTv, shopNameTv, emailTv, tabProductsTv, tabOrdersTv, filterProductTv,filteredOrdersTv;
    private ImageButton logoutBtn, editProfileBtn, addProductBtn, filterProductBtn, filterOrderBtn, moreBtn;
    private RelativeLayout productsRl, ordersRl;
    private EditText searchProductEt;
    private ImageView profileIv;
    private RecyclerView productsRv, ordersRv;
    private FirebaseAuth firebaseAuth;
    private ProgressDialog progressDialog;
    private ArrayList<ModelProduct> productList;
    private AdapterProductSeller adapterProductSeller;
    private ArrayList<ModelOrderShop> orderShopArrayList;
    private AdapterOrderShop adapterOrderShop;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_seller);
        nameTv = findViewById(R.id.nameTv);
        logoutBtn = findViewById(R.id.logoutBtn);
        editProfileBtn = findViewById(R.id.editProfileBtn);
        addProductBtn = findViewById(R.id.addProductBtn);
        shopNameTv = findViewById(R.id.shopNameTv);
        profileIv = findViewById(R.id.profileIv);
        emailTv = findViewById(R.id.emailTv);
        tabProductsTv = findViewById(R.id.tabProductsTv);
        tabOrdersTv = findViewById(R.id.tabordersTv);
        productsRl = findViewById(R.id.productsRl);
        ordersRl = findViewById(R.id.ordersRl);
        searchProductEt= findViewById(R.id.searchProductEt);
        filterProductBtn = findViewById(R.id.filterProductBtn);
        filterProductTv = findViewById(R.id.filteredProductsTv);
        productsRv = findViewById(R.id.productsRv);
        filteredOrdersTv = findViewById(R.id.filteredOrdersTv);
        filterOrderBtn = findViewById(R.id.filterOrderBtn);
        ordersRv= findViewById(R.id.ordersRv);
        moreBtn = findViewById(R.id.moreBtn);

        firebaseAuth = FirebaseAuth.getInstance();
        progressDialog = new ProgressDialog(this);
        progressDialog.setTitle("Please wait");
        progressDialog.setCanceledOnTouchOutside(false);


        checkUser();
        loadAllProducts();
        loadAllOrders();
        showProductsUI();

        searchProductEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence s, int i, int i1, int i2) {
                try {
                    adapterProductSeller.getFilter().filter(s);
                }
                catch (Exception e) {
                    e.printStackTrace();

                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });


        logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                makeMeOffline();

            }
        });
        editProfileBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
        addProductBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainSellerActivity.this, AddProductActivity.class));
            }
        });
        tabProductsTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showProductsUI();
            }
        });
        tabOrdersTv.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showOrdersUI();
            }
        });
        filterProductBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder = new AlertDialog.Builder(MainSellerActivity.this);
                builder.setTitle("Choose Category:")
                        .setItems(constants.ProductCategories1, new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                String selected = constants.ProductCategories1 [which];
                                filterProductTv.setText (selected);
                                if (selected.equals("ALL")){
                                    //load all
                                    loadAllProducts();
                                }
                                else {
                                    //load filtered
                                    loadFilteredProducts (selected);
                                }
                            }
                        }).show();
            }
                        });
        filterOrderBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //options to display in dialog
                String[] options = {"ALL", "In Progress", "Completed", "Cancelled"};
                //dialog
                AlertDialog. Builder builder = new AlertDialog.Builder( MainSellerActivity. this);
                builder.setTitle("Filter Orders:")
                        .setItems (options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        //handle item clicks
                        if (which==0){
                            //All clicked
                            filteredOrdersTv.setText ("Showing All Orders");
                            adapterOrderShop.getFilter().filter(  ""); //show al
                        }
                        else {
                            String optionClicked = options [which];
                            filteredOrdersTv.setText("Showing"+optionClicked+" Orders");
                                    adapterOrderShop.getFilter().filter(optionClicked);
                        }
                    }
                })
                            .show();
            }
                });
        PopupMenu popupMenu = new PopupMenu(  MainSellerActivity. this, moreBtn);
//add menu items to our menu

        popupMenu.getMenu().add("Promotion Codes");
//handle menu item click
                popupMenu.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem menuItem) {
                if (menuItem.getTitle() == "Promotion Codes") {
                    startActivity(new Intent(MainSellerActivity.this, PromotionCodesActivity.class));
                } else {
                }

                return true;
            }
                });
//show more options: Settings, Reviews, Promotion Codes
                moreBtn.setOnClickListener(new
               View.OnClickListener() {
                   @Override
                   public void onClick(View view) {
                       popupMenu.show();
                   }
               });
            }

    private void loadAllOrders()
    {orderShopArrayList = new ArrayList<>();
//load orders of shop
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference (  "Users");
        ref.child(firebaseAuth.getUid()).child("Orders")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange (@NonNull DataSnapshot dataSnapshot) {
                        //clear list before adding new data in it
                        orderShopArrayList.clear();
                        for (DataSnapshot ds : dataSnapshot.getChildren()) {
                            ModelOrderShop modelOrderShop = ds.getValue(ModelOrderShop.class);
                            //add to list
                            orderShopArrayList.add(modelOrderShop);
                        }
                        adapterOrderShop = new AdapterOrderShop( MainSellerActivity. this, orderShopArrayList);
//set adapter to recyclerview
                        ordersRv.setAdapter(adapterOrderShop);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }

    private void loadFilteredProducts(String selected) {productList = new ArrayList<>();
        //get all products
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Users");
        reference.child(firebaseAuth.getUid()).child("Products")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        //before getting reset list
                        productList.clear();
                        for (DataSnapshot ds : dataSnapshot.getChildren()) {

                            String productCategory
                                    = ""+ds.child("product Category").getValue();
//if selected category matches product category then add in list
                            if (selected.equals(productCategory)) {
                                String productId = ds.child("productId").getValue().toString();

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
                                productList.add (modelProduct);
                            }
                        }
                        //setup adapter
                        adapterProductSeller = new AdapterProductSeller(MainSellerActivity.this, productList);
                        //set adapter
                        productsRv.setAdapter(adapterProductSeller);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                    }
                });

    }

    private void loadAllProducts() {
        productList = new ArrayList<>();
        //get all products
        DatabaseReference reference = FirebaseDatabase.getInstance().getReference("Users");
        reference.child(firebaseAuth.getUid()).child("Products")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        //before getting reset list
                        productList.clear();
                        for (DataSnapshot ds : dataSnapshot.getChildren()) {
                        String productId = ds.child("productId").getValue().toString();
                        String productCategory = ds.child("product Category").getValue().toString();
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

                            productList.add(modelProduct);

                            Log.d("MainSellerActivityyy", ds.child("productId").getValue().toString());
                        }



                        //setup adapter
                        adapterProductSeller = new AdapterProductSeller(MainSellerActivity.this, productList);
                        //set adapter
                        productsRv.setAdapter(adapterProductSeller);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                    }
                });
    }
    private void showProductsUI () {
        //show products ui and hide orders ui

        productsRl.setVisibility(View.VISIBLE);
        ordersRl.setVisibility (View. GONE);
        tabProductsTv.setTextColor(getResources().getColor (R.color.black));
        tabProductsTv.setBackgroundResource(R.drawable.shape_rect04);
        tabOrdersTv.setTextColor (getResources ().getColor(R.color.white));
        tabOrdersTv.setBackgroundColor(getResources ().getColor (android.R.color. transparent));
    }
    private void showOrdersUI() {
        //show orders ui and hide products ui
        productsRl.setVisibility(View.GONE);
        ordersRl.setVisibility(View.VISIBLE);
        tabProductsTv.setTextColor(getResources
                ().getColor(R.color.white));
        tabProductsTv.setBackgroundColor(getResources().getColor(android.R.color.transparent));
        tabOrdersTv.setTextColor(getResources().getColor(R.color.black));
        tabOrdersTv.setBackgroundResource(R.drawable.shape_rect04);
    }
    private void makeMeOffline(){
        progressDialog.setMessage("Logging Out...");
        HashMap<String, Object> hashMap = new HashMap();
        hashMap.put("online", "false");
        //update value to db
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users");
        ref.child(firebaseAuth.getUid()).updateChildren(hashMap)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void avoid) {
                        //update successfully
                        firebaseAuth.signOut();
                        checkUser();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        //failed updating
                        progressDialog.dismiss();
                        Toast.makeText(MainSellerActivity.this, "" + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void checkUser() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user == null) {
            startActivity(new Intent(MainSellerActivity.this, LoginActivity.class));
            finish();
        } else {
            loadMyInfo();
        }
    }
    private void loadMyInfo() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference( "Users");
        ref.orderByChild("uid").equalTo(firebaseAuth.getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        for (DataSnapshot ds: dataSnapshot.getChildren()) {
                            String name = "" + ds.child("name").getValue();
                            String email = ""+ds.child("email").getValue();
                            String shopName = ""+ds.child("shopName").getValue();
                            String profileImage = ""+ds.child("profileImage").getValue();
                            String accountType = "" + ds.child("accountType").getValue();
                            nameTv.setText(name + " (" + accountType + ")");
                            nameTv.setText (name);
                            shopNameTv.setText (shopName);
                            emailTv.setText (email);
                            try {
                                Picasso.get().load(profileImage).placeholder (R.drawable.ic_store_gray). into(profileIv) ;
                            }
                            catch (Exception e) {
                                profileIv.setImageResource(R.drawable.ic_store_gray);
                            }

                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
    }
}