package com.mycompany.pbo_praktik;

public class PenjualanMember implements Transaksi {

    @Override
    public void prosesTransaksi() {
        System.out.println(
            "=== PENJUALAN MEMBER ==="
        );

        // Proses penjualan dengan diskon
    }
}