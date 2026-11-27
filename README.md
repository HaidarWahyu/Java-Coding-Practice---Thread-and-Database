**Nama:** Haidar Wahyu Yasari
**NIM:** F1D02410114

Aplikasi Java Swing sederhana untuk mengelola data barang di gudang, terhubung ke database MySQL menggunakan JDBC.

## Penjelasan Kode

### Main.java

Titik awal program. Membuat dan menampilkan jendela `InventoryGUI` melalui `SwingUtilities.invokeLater`, sehingga GUI dibuat di thread khusus tampilan (Event Dispatch Thread).

### DBConnection.java

Menyimpan alamat database, username, dan password MySQL. Method `getConnection()` digunakan oleh DAO setiap kali ingin terhubung ke database `inventory_gudang`.

### Barang.java

Class model yang mewakili satu data barang, berisi atribut id, nama, stok, dan harga beserta getter dan setter-nya. Data dari database diubah menjadi objek `Barang` sebelum ditampilkan di tabel.

### BarangDAO.java

Berisi semua proses yang berhubungan dengan database, sehingga GUI tidak menulis query SQL secara langsung.

- `tambah()` — menyimpan barang baru ke tabel `barang` lalu mengembalikan id yang dibuat otomatis oleh database.
- `ambilSemua()` — mengambil semua data barang, membaca hasilnya baris per baris dengan ResultSet, lalu menyimpannya ke dalam List.
- `ubah()` — memperbarui nama, stok, dan harga barang berdasarkan id.
- `hapus()` — menghapus barang berdasarkan id.
- `ubahStok()` — memproses barang masuk atau keluar menggunakan **transaction**. Method ini mengecek stok saat ini, menghitung stok baru, mengubah stok di tabel `barang`, dan mencatat riwayatnya di tabel `riwayat_stok`. Jika semua berhasil, perubahan disimpan dengan commit. Jika ada yang gagal (misalnya stok tidak cukup untuk barang keluar), semua perubahan dibatalkan dengan rollback sehingga data tetap konsisten.

Semua query menggunakan PreparedStatement agar aman dari SQL Injection.

### InventoryGUI.java

Tampilan utama aplikasi yang terdiri dari form input (nama, stok, harga), tabel data barang, tombol CRUD, input jumlah untuk barang masuk/keluar, dan label status.

- Saat aplikasi dibuka, data barang langsung dimuat ke tabel.
- Saat baris tabel diklik, datanya otomatis muncul di form sehingga bisa diubah atau dihapus.
- Tombol **Tambah**, **Update**, **Hapus**, dan **Refresh** memanggil method CRUD di DAO.
- Tombol **Barang Masuk** dan **Barang Keluar** memanggil method transaction di DAO.
- Sebelum diproses, input divalidasi terlebih dahulu (tidak boleh kosong, stok/harga/jumlah harus berupa angka).

Setiap tombol ditekan, program melakukan tiga langkah:

1. Semua tombol dinonaktifkan dan label status menampilkan "Saving..." agar tombol tidak ditekan berkali-kali.
2. Proses database dijalankan di **thread baru** agar tampilan tidak freeze selama menunggu database.
3. Setelah selesai, tabel dan label status diperbarui melalui `SwingUtilities.invokeLater`, lalu tombol diaktifkan kembali. Jika terjadi error, pesan error ditampilkan dalam jendela dialog.

Pada thread juga ditambahkan jeda 1 detik sebagai simulasi proses database yang lambat, agar status "Saving..." dapat terlihat.

## Cara Menjalankan

1. Jalankan MySQL di XAMPP.
2. Import `database/inventory_gudang.sql` melalui phpMyAdmin.
3. Masukkan `mysql-connector-j.jar` ke folder `lib/` dan tambahkan ke Referenced Libraries di VS Code.
4. Jalankan `Main.java`.



###GUI

<img width="626" height="467" alt="image" src="https://github.com/user-attachments/assets/1c85e788-2d3d-4ada-850a-a41ed349b168" />
