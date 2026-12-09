package com.mycompany.pbo_praktik;

import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Main {

    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {

        Connection conn = KoneksiDB.getConnection();

        if (conn == null) {
            System.out.println("Database tidak terhubung!");
            return;
        }

        try {
            System.out.println("=== INPUT DATA BARANG ===");

            System.out.print("ID Barang       : ");
            String idBarang = input.nextLine();

            System.out.print("Nama Barang     : ");
            String namaBarang = input.nextLine();

            System.out.print("Harga           : ");
            double harga = input.nextDouble();

            System.out.print("Stok            : ");
            int stok = input.nextInt();
            input.nextLine();

            Barang barang = new Barang(
                idBarang, namaBarang, harga, stok
            );

            String sqlBarang =
                "INSERT INTO barang " +
                "(id_barang, nama_barang, harga, stok) " +
                "VALUES (?, ?, ?, ?)";

            PreparedStatement psBarang =
                conn.prepareStatement(sqlBarang);

            psBarang.setString(1, barang.getIdBarang());
            psBarang.setString(2, barang.getNamaBarang());
            psBarang.setDouble(3, barang.getHarga());
            psBarang.setInt(4, barang.getStok());

            psBarang.executeUpdate();

            System.out.println(
                "Data barang berhasil disimpan!"
            );

            System.out.println("\n=== TRANSAKSI PENJUALAN ===");

            System.out.print(
                "Kode Member (kosong jika non-member): "
            );

            String kodeMember = input.nextLine();

            boolean member = !kodeMember.trim().isEmpty();

            System.out.print(
                "Pilih Paket Bundling? (Y/T): "
            );

            String pilihan = input.nextLine();

            String namaPaket = "";
            double totalBelanja;

            if (pilihan.equalsIgnoreCase("Y")) {

                System.out.println(
                    "Pilih Paket:"
                );

                System.out.println(
                    "1. Hemat Sehat (Aqua + Roti) - Rp 8.000"
                );

                System.out.print("Pilihan Paket: ");
                int paket = input.nextInt();
                input.nextLine();

                if (paket == 1) {
                    namaPaket = "Hemat Sehat";
                    totalBelanja = 8000;
                } else {
                    System.out.println(
                        "Paket tidak tersedia!"
                    );
                    return;
                }

            } else {
                System.out.print("Jumlah barang: ");
                int jumlah = input.nextInt();
                input.nextLine();

                barang.kurangiStok(jumlah);

                namaPaket = barang.getNamaBarang();
                totalBelanja = barang.getHarga() * jumlah;
            }

            double diskon = 0;

            if (member) {
                diskon = totalBelanja * 0.10;
            }

            double totalBayar = totalBelanja - diskon;

            System.out.println("\n=== RINCIAN TRANSAKSI ===");

            System.out.println(
                "Kode Member : " +
                (member ? kodeMember : "Non-Member")
            );

            System.out.println(
                "Item        : " + namaPaket
            );

            System.out.println(
                "Total       : Rp " + totalBelanja
            );

            System.out.println(
                "Diskon      : Rp " + diskon
            );

            System.out.println(
                "Total Bayar : Rp " + totalBayar
            );

            System.out.println(
                "Metode Bayar: Tunai"
            );

            System.out.print(
                "\nMasukkan uang pembayaran: Rp "
            );

            double uang = input.nextDouble();

            if (uang < totalBayar) {
                System.out.println(
                    "Uang pembayaran tidak mencukupi!"
                );
                return;
            }

            double kembalian = uang - totalBayar;

            System.out.println(
                "Pembayaran berhasil!"
            );

            System.out.println(
                "Kembalian: Rp " + kembalian
            );

            // Menyimpan transaksi ke database
            String sqlTransaksi =
                "INSERT INTO transaksi " +
                "(kode_transaksi, total, diskon, " +
                "total_bayar, metode_pembayaran, status_member) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

            PreparedStatement psTransaksi =
                conn.prepareStatement(sqlTransaksi);

            String kodeTransaksi =
                "TRS" + System.currentTimeMillis();

            psTransaksi.setString(1, kodeTransaksi);
            psTransaksi.setDouble(2, totalBelanja);
            psTransaksi.setDouble(3, diskon);
            psTransaksi.setDouble(4, totalBayar);
            psTransaksi.setString(5, "Tunai");
            psTransaksi.setString(
                6, member ? "Member" : "Non-Member"
            );

            psTransaksi.executeUpdate();

            System.out.println(
                "\nData transaksi berhasil disimpan!"
            );

            System.out.println(
                "Kode Transaksi: " + kodeTransaksi
            );

        } catch (SQLException e) {

            System.out.println(
                "Terjadi kesalahan database: " +
                e.getMessage()
            );

        } catch (IllegalArgumentException e) {

            System.out.println(e.getMessage());

        } finally {

            try {
                conn.close();
            } catch (SQLException e) {
                System.out.println(
                    "Gagal menutup koneksi database."
                );
            }

            input.close();
        }
    }
}