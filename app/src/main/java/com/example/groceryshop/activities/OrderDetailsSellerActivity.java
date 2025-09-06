package com.example.groceryshop.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.example.groceryshop.R;
import com.example.groceryshop.adapters.AdapterOrderedItem;
import com.example.groceryshop.models.ModelOrderedItem;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;

public class OrderDetailsSellerActivity extends AppCompatActivity {

    private ImageButton backBtn, editBtn, mapBtn;
    private TextView orderIdTv, dateTv, orderStatusTv, emailTv, phoneTv, totalItemsTv, amountTv, addressTv;
    private RecyclerView itemsRv;
    String orderId, orderBy;
    String sourceLatitude, sourceLongitude, destinationLatitude, destinationLongitude;
    private FirebaseAuth firebaseAuth;
    private ArrayList<ModelOrderedItem> orderedItemArrayList;
    private AdapterOrderedItem adapterOrderedItem;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details_seller);
        //init ui views
        backBtn =
                findViewById(R.id.backBtn);
        editBtn = findViewById(R.id.editBtn);
        mapBtn = findViewById(R.id.mapBtn);
        orderIdTv = findViewById(R.id.orderIdTv);
        dateTv = findViewById(R.id.dateTv);
        orderStatusTv = findViewById(R.id.orderStatusTv);
        emailTv = findViewById(R.id.emailTv);
        phoneTv = findViewById(R.id.phoneTv);
        totalItemsTv = findViewById(R.id.totalItemsTv);
        amountTv = findViewById(R.id.amountTv);
        addressTv = findViewById(R.id.addressTv);
        itemsRv = findViewById(R.id.itemsRv);
        //get data from intent
        orderId = getIntent().getStringExtra("orderId");
                orderBy = getIntent().getStringExtra( "orderBy");
        firebaseAuth = FirebaseAuth.getInstance();
        loadMyInfo();
        loadBuyerInfo();
        loadOrderDetails();
    loadOrderedItems();
        backBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
            }
        });

        mapBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openMap();
            }
        });
        editBtn.setOnClickListener(new
                                           View.OnClickListener() {
                                               @Override
                                               public void onClick(View view) {
                                                   //edit order status; In Progress, Completed, Cancelled
                                                   editorderStatusDialog();
                                               }
                                           });
    }
    private void editorderStatusDialog() {
        //options to display in dialog
        final String[] options = {"In Progress", "Completed", "Cancelled"};
        //dialog
        AlertDialog.Builder builder = new AlertDialog. Builder(  this);
        builder.setTitle("Edit Order Status")
                .setItems (options, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        //handle item clikcs
                        String selectedOptions = options[i];
                        editorderStatus (selectedOptions);

                    }
                })
                .show();
}

    private void editorderStatus(String selectedOptions) {
        HashMap<String, Object> hashMap = new HashMap<>();
        hashMap.put("orderStatus", ""+selectedOptions);
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference( "Users");
        ref.child(firebaseAuth.getUid()).child("Orders").child (orderId)
                      .updateChildren (hashMap)
              .addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess (Void avoid) {
                //status updated
                Toast.makeText(OrderDetailsSellerActivity.this, "Order is now " + selectedOptions, Toast.LENGTH_SHORT).show();
            }
            })
                    .addOnFailureListener(new OnFailureListener() {
                @Override
                public void onFailure (@NonNull Exception e) {
                    //failed updating status, show reason
                    Toast.makeText(  OrderDetailsSellerActivity. this, ""+e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
    }

    private void loadOrderDetails() {
        //load detailed info of this order, based on order id
        DatabaseReference ref =
                FirebaseDatabase.getInstance().getReference( "Users");
        ref.child(firebaseAuth.getUid()).child("Orders").child(orderId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        //get order info
                        String
                                orderBy = "" + dataSnapshot.child("orderBy").getValue();
                        String orderCost = "" + dataSnapshot.child("orderCost").getValue();
                        String orderId = "" + dataSnapshot.child("orderId").getValue();
                        String orderStatus = "" + dataSnapshot.child("orderStatus").getValue();
                        String orderTime = "" + dataSnapshot.child("orderTime").getValue();
                        String
                                orderTo = "" + dataSnapshot.child("orderTo").getValue();
                        String deliveryFee = "" + dataSnapshot.child("deliveryFee").getValue();
                        String latitude = "" + dataSnapshot.child("latitude").getValue();
                        String longitude = "" + dataSnapshot.child("longitude").getValue();
                        String discount = ""+dataSnapshot.child("discount").getValue();

                        if (discount.equals("null")|| discount.equals("")) {
                            //value is either null or "e"
                            discount = "& Discount Rs0";
                        }
                        else {
                            discount = "& Discount Rs"+discount;
                        }

                        //convert timestamp
                        Calendar calendar = Calendar.getInstance();
                        calendar.setTimeInMillis(Long.parseLong(orderTime));
                        String dateFormated = DateFormat.format("dd/MM/yyyy", calendar).toString();
                        //order status
                        //order status
                        if (orderStatus.equals("In Progress")) {
                                orderStatusTv.setTextColor (getResources ().getColor (com.google.android.material.R.color.design_default_color_primary));
                        }
                        else if (orderStatus.equals("Completed")){
                        orderStatusTv.setTextColor (getResources ().getColor (R.color.colorGreen));
                         }
                       else if (orderStatus.equals("Cancelled")){
                        }
                             orderStatusTv.setTextColor (getResources ().getColor (R.color.colorRed));
//set data
                        orderIdTv.setText (orderId);
                        orderStatusTv.setText (orderStatus);
                        amountTv.setText(""+orderCost + "[Including delivery fee Rs"+deliveryFee+""+discount+"]");
                        dateTv.setText (dateFormated);
                    findAddress(latitude, longitude); // to find delivery address
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });
                }
public void findAddress(String Latitude, String Longitude){

}
    private void openMap() {
        //saddr means soruce address
        //daddr means destination address
        String address = "https://maps.google.com/maps?saddr=" + sourceLatitude + "," + sourceLongitude + "&daddr=" + destinationLatitude + "," + destinationLongitude;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(address));
        startActivity (intent);
    }

    private void loadMyInfo() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference( "Users");
        ref.child(firebaseAuth.getUid())
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange (@NonNull DataSnapshot dataSnapshot) {
                        sourceLatitude = ""+dataSnapshot.child("latitude").getValue();
                        sourceLongitude = ""+dataSnapshot.child("longitude").getValue();
                    }
                    @Override
                    public void onCancelled (@NonNull DatabaseError databaseError) {
                    }
                });
    }

    private void loadBuyerInfo() {
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference(  "Users");
        ref.child(orderBy)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        //get buyer info
                        destinationLatitude = "" + dataSnapshot.child("latitude").getValue();
                        destinationLongitude = "" + dataSnapshot.child("longitude").getValue();
                        String email = "" + dataSnapshot.child("email").getValue();
                        String phone = "" + dataSnapshot.child("phone").getValue();
                        //set info
                        emailTv.setText(email);
                        phoneTv.setText(phone);
                    }


                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                    }
                });
                    }

    private void loadOrderedItems() {
        //load the products/items of order
        //init list
        orderedItemArrayList = new ArrayList<>();
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Users");
        ref.child(firebaseAuth.getUid()).child("Orders").child(orderId).child("Items")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                        orderedItemArrayList.clear(); //before adding data clear list
                        for (DataSnapshot ds : dataSnapshot.getChildren()) {
                            ModelOrderedItem modelOrderedItem = ds.getValue(ModelOrderedItem.class);
                            //add to list
                            orderedItemArrayList.add(modelOrderedItem);
                        }
                        //setup adapter
                        adapterOrderedItem = new AdapterOrderedItem(OrderDetailsSellerActivity.this, orderedItemArrayList);
                        //set adapter to our recyclerview
                        itemsRv.setAdapter(adapterOrderedItem);
                        //set total number of items/products in order
                        totalItemsTv.setText("" + dataSnapshot.getChildrenCount());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError databaseError) {
                    }
                });
    }
}