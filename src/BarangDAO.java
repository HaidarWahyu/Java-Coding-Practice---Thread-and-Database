import java.sql.*;
import java.util.*;

public class BarangDAO {
    public int tambah(Barang b) throws SQLException {
        String sql = "INSERT INTO barang (nama, stok, harga) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, b.getNama());
            ps.setInt(2, b.getStok());
            ps.setDouble(3, b.getHarga());
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal mendapatkan id barang baru");
    }

    public List<Barang> ambilSemua() throws SQLException {
        String sql = "SELECT id, nama, stok, harga FROM barang ORDER BY id";
        List<Barang> daftar = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Barang b = new Barang(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getInt("stok"),
                        rs.getDouble("harga")
                );
                daftar.add(b);
            }
        }
        return daftar;
    }

    public void ubah(Barang b) throws SQLException {
        String sql = "UPDATE barang SET nama = ?, stok = ?, harga = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, b.getNama());
            ps.setInt(2, b.getStok());
            ps.setDouble(3, b.getHarga());
            ps.setInt(4, b.getId());
            ps.executeUpdate();
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM barang WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void ubahStok(int barangId, String jenis, int jumlah) throws SQLException {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int stokSekarang;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT stok FROM barang WHERE id = ?")) {
                ps.setInt(1, barangId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Barang tidak ditemukan");
                    }
                    stokSekarang = rs.getInt("stok");
                }
            }

            int stokBaru;
            if (jenis.equals("MASUK")) {
                stokBaru = stokSekarang + jumlah;
            } else {
                stokBaru = stokSekarang - jumlah;
                if (stokBaru < 0) {
                    throw new SQLException("Stok tidak cukup! Stok sekarang: " + stokSekarang);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE barang SET stok = ? WHERE id = ?")) {
                ps.setInt(1, stokBaru);
                ps.setInt(2, barangId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO riwayat_stok (barang_id, jenis, jumlah) VALUES (?, ?, ?)")) {
                ps.setInt(1, barangId);
                ps.setString(2, jenis);
                ps.setInt(3, jumlah);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
}
