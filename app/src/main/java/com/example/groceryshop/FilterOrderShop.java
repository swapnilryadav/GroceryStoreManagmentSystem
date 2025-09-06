package com.example.groceryshop;

import android.widget.Filter;
import android.widget.Filterable;


import com.example.groceryshop.adapters.AdapterOrderShop;
import com.example.groceryshop.models.ModelOrderShop;


import java.util.ArrayList;

public class FilterOrderShop extends Filter  {
    private AdapterOrderShop adapter;
    private ArrayList<ModelOrderShop> filterList;

    public FilterOrderShop(AdapterOrderShop adapter, ArrayList<ModelOrderShop> filterList) {
        this.adapter = adapter;
        this.filterList = filterList;
    }

    @Override
    protected FilterResults performFiltering(CharSequence constraint) {
        FilterResults results = new FilterResults();
        //validate data for search query

        //change to upper case, to make case insensitiv
        if (constraint != null && constraint.length() > 0) {
            constraint = constraint.toString().toUpperCase();
            //store our filtered list
            ArrayList<ModelOrderShop> filteredModels = new ArrayList<>();
            for (int i = 0; i < filterList.size(); i++) {
                //check, search by title and category
                if (filterList.get(i).getOrderStatus().toUpperCase().contains(constraint) ) {

                    //add filtered data to list
                    filteredModels.add(filterList.get(i));
                }
            }
            results.count = filteredModels.size();
            results.values = filteredModels;
        } else {
            results.count = filterList.size();
            results.values = filterList;

        }
        return results;
    }
        @Override
        protected void publishResults (CharSequence constraint, FilterResults results) {
            adapter.orderShopArrayList = (ArrayList<ModelOrderShop>) results.values;
            //refresh adapter
            adapter.notifyDataSetChanged();
        }


}
