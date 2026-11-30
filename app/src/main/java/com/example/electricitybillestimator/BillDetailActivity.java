package com.example.electricitybillestimator;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class BillDetailActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText editUnit;
    SeekBar seekBarRebate;
    TextView tvRebate, tvTotalCharges, tvFinalCost;
    Button btnUpdate, btnDelete, btnBack;
    DataHelper dbHelper;
    int billId;
    int currentRebate = 0;

    String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
            getSupportActionBar().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#0D47A1")));
        }

        dbHelper = new DataHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerMonth = findViewById(R.id.detailSpinnerMonth);
        editUnit = findViewById(R.id.detailEditUnit);
        seekBarRebate = findViewById(R.id.detailSeekBarRebate);
        tvRebate = findViewById(R.id.detailTvRebate);
        tvTotalCharges = findViewById(R.id.detailTvTotalCharges);
        tvFinalCost = findViewById(R.id.detailTvFinalCost);
        btnUpdate = findViewById(R.id.btnUpdateBill);
        btnDelete = findViewById(R.id.btnDeleteBill);
        btnBack = findViewById(R.id.btnBackDetail);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                currentRebate = progress;
                tvRebate.setText("Rebate Percentage: " + currentRebate + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        loadBillDetails();

        btnUpdate.setOnClickListener(v -> updateBill());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadBillDetails() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM bills WHERE id = " + billId, null);

        if (cursor.moveToFirst()) {
            String month = cursor.getString(1);
            double unit = cursor.getDouble(2);
            double totalCharges = cursor.getDouble(3);
            int rebate = (int) cursor.getDouble(4);
            double finalCost = cursor.getDouble(5);

            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerMonth.setSelection(i);
                    break;
                }
            }

            editUnit.setText(String.valueOf(unit));
            currentRebate = rebate;
            seekBarRebate.setProgress(rebate);
            tvRebate.setText("Rebate Percentage: " + rebate + "%");
            tvTotalCharges.setText(String.format("Total Charges: RM %.2f", totalCharges));
            tvFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));
        }
        cursor.close();
    }

    private void updateBill() {
        String unitStr = editUnit.getText().toString().trim();
        if (unitStr.isEmpty()) {
            editUnit.setError("Please enter electricity units");
            return;
        }
        double units = Double.parseDouble(unitStr);
        if (units < 1 || units > 1000) {
            editUnit.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        double totalCharges = MainActivity.calculateTariff(units);
        double finalCost = totalCharges - (totalCharges * (currentRebate / 100.0));
        String month = spinnerMonth.getSelectedItem().toString();

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        String sql = "UPDATE bills SET month='" + month + "', unit=" + units +
                ", total_charges=" + totalCharges + ", rebate=" + currentRebate +
                ", final_cost=" + finalCost + " WHERE id=" + billId;
        db.execSQL(sql);

        Toast.makeText(this, "Record Updated Successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    SQLiteDatabase db = dbHelper.getWritableDatabase();
                    db.execSQL("DELETE FROM bills WHERE id=" + billId);
                    Toast.makeText(this, "Record Deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}