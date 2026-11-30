package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class BillListActivity extends AppCompatActivity {

    ListView listViewBills;
    Button btnBackFromList;
    DataHelper dbHelper;
    int[] billIds;
    String[] listItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Saved Monthly Bills");
            getSupportActionBar().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#0D47A1")));
        }

        dbHelper = new DataHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        btnBackFromList = findViewById(R.id.btnBackFromList);

        btnBackFromList.setOnClickListener(v -> finish());

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(BillListActivity.this, BillDetailActivity.class);
            intent.putExtra("BILL_ID", billIds[position]);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, month, final_cost FROM bills ORDER BY id DESC", null);

        int count = cursor.getCount();
        billIds = new int[count];
        listItems = new String[count];

        if (count == 0) {
            Toast.makeText(this, "No saved bills found.", Toast.LENGTH_SHORT).show();
        }

        for (int i = 0; i < count; i++) {
            cursor.moveToPosition(i);
            billIds[i] = cursor.getInt(0);
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(2);

            listItems[i] = String.format("%s  —  RM %.2f", month, finalCost);
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                listItems
        );
        listViewBills.setAdapter(adapter);
    }
}