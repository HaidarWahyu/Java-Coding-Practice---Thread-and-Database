import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class InventoryGUI extends JFrame {
    private JTextField tfNama  = new JTextField(15);
    private JTextField tfStok  = new JTextField(15);
    private JTextField tfHarga = new JTextField(15);
    private JTextField tfJumlah = new JTextField(5);

    private JButton btnTambah  = new JButton("Tambah");
    private JButton btnUpdate  = new JButton("Update");
    private JButton btnHapus   = new JButton("Hapus");
    private JButton btnRefresh = new JButton("Refresh");
    private JButton btnMasuk   = new JButton("Barang Masuk");
    private JButton btnKeluar  = new JButton("Barang Keluar");

    private JLabel lblStatus = new JLabel("Siap");

    private DefaultTableModel model;
    private JTable table;

    private BarangDAO dao = new BarangDAO();

    private int idTerpilih = -1;

    private static final int DELAY_DEMO = 1000;

    public InventoryGUI() {
        super("Inventory Gudang");
        susunTampilan();
        pasangEvent();

        setSize(650, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        muatData("Data berhasil dimuat");
    }

    private void susunTampilan() {
        JPanel panelForm = new JPanel(new GridLayout(3, 2, 5, 5));
        panelForm.setBorder(BorderFactory.createTitledBorder("Data Barang"));
        panelForm.add(new JLabel("Nama Barang:"));
        panelForm.add(tfNama);
        panelForm.add(new JLabel("Stok:"));
        panelForm.add(tfStok);
        panelForm.add(new JLabel("Harga:"));
        panelForm.add(tfHarga);

        model = new DefaultTableModel(new String[]{"ID", "Nama", "Stok", "Harga"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);

        JPanel panelCrud = new JPanel();
        panelCrud.add(btnTambah);
        panelCrud.add(btnUpdate);
        panelCrud.add(btnHapus);
        panelCrud.add(btnRefresh);

        JPanel panelStok = new JPanel();
        panelStok.setBorder(BorderFactory.createTitledBorder("Mutasi Stok (Transaction)"));
        panelStok.add(new JLabel("Jumlah:"));
        panelStok.add(tfJumlah);
        panelStok.add(btnMasuk);
        panelStok.add(btnKeluar);

        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel panelBawah = new JPanel(new GridLayout(3, 1));
        panelBawah.add(panelCrud);
        panelBawah.add(panelStok);
        panelBawah.add(lblStatus);

        add(panelForm, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);
    }

    private void pasangEvent() {
        btnTambah.addActionListener(e -> tambahBarang());
        btnUpdate.addActionListener(e -> updateBarang());
        btnHapus.addActionListener(e -> hapusBarang());
        btnRefresh.addActionListener(e -> muatData("Data berhasil di-refresh"));
        btnMasuk.addActionListener(e -> mutasiStok("MASUK"));
        btnKeluar.addActionListener(e -> mutasiStok("KELUAR"));

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                idTerpilih = (int) model.getValueAt(row, 0);
                tfNama.setText(model.getValueAt(row, 1).toString());
                tfStok.setText(model.getValueAt(row, 2).toString());
                tfHarga.setText(model.getValueAt(row, 3).toString());
            }
        });
    }

    private void muatData(String pesanSelesai) {
        setSibuk(true, "Loading...");

        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(DELAY_DEMO);
                List<Barang> daftar = dao.ambilSemua();

                SwingUtilities.invokeLater(() -> {
                    model.setRowCount(0);
                    idTerpilih = -1;
                    for (Barang b : daftar) {
                        model.addRow(new Object[]{b.getId(), b.getNama(), b.getStok(), b.getHarga()});
                    }
                    setSibuk(false, pesanSelesai);
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> tampilkanError(ex));
            }
        });
        thread.start();
    }

    private void tambahBarang() {
        Barang baru = bacaForm();
        if (baru == null) return;

        setSibuk(true, "Saving...");

        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(DELAY_DEMO);
                int idBaru = dao.tambah(baru);

                SwingUtilities.invokeLater(() -> {
                    kosongkanForm();
                    muatData("Barang tersimpan (id = " + idBaru + ")");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> tampilkanError(ex));
            }
        });
        thread.start();
    }

    private void updateBarang() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel dulu");
            return;
        }
        Barang data = bacaForm();
        if (data == null) return;
        data.setId(idTerpilih);

        setSibuk(true, "Updating...");

        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(DELAY_DEMO);
                dao.ubah(data);

                SwingUtilities.invokeLater(() -> {
                    kosongkanForm();
                    muatData("Barang berhasil di-update");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> tampilkanError(ex));
            }
        });
        thread.start();
    }

    private void hapusBarang() {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel dulu");
            return;
        }
        int yakin = JOptionPane.showConfirmDialog(this, "Yakin hapus barang ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (yakin != JOptionPane.YES_OPTION) return;

        int idHapus = idTerpilih;

        setSibuk(true, "Deleting...");

        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(DELAY_DEMO);
                dao.hapus(idHapus);

                SwingUtilities.invokeLater(() -> {
                    kosongkanForm();
                    muatData("Barang berhasil dihapus");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> tampilkanError(ex));
            }
        });
        thread.start();
    }

    private void mutasiStok(String jenis) {
        if (idTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel dulu");
            return;
        }
        int jumlah;
        try {
            jumlah = Integer.parseInt(tfJumlah.getText().trim());
            if (jumlah <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus angka lebih dari 0");
            return;
        }
        int idBarang = idTerpilih;

        setSibuk(true, "Saving... (barang " + jenis.toLowerCase() + ")");

        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(DELAY_DEMO);
                dao.ubahStok(idBarang, jenis, jumlah);

                SwingUtilities.invokeLater(() -> {
                    tfJumlah.setText("");
                    kosongkanForm();
                    muatData("Barang " + jenis.toLowerCase() + " sebanyak " + jumlah + " berhasil dicatat");
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> tampilkanError(ex));
            }
        });
        thread.start();
    }

    private void setSibuk(boolean sibuk, String pesan) {
        btnTambah.setEnabled(!sibuk);
        btnUpdate.setEnabled(!sibuk);
        btnHapus.setEnabled(!sibuk);
        btnRefresh.setEnabled(!sibuk);
        btnMasuk.setEnabled(!sibuk);
        btnKeluar.setEnabled(!sibuk);

        lblStatus.setText(pesan);
        lblStatus.setForeground(sibuk ? new Color(200, 120, 0) : new Color(0, 130, 0));
    }

    private void tampilkanError(Exception ex) {
        setSibuk(false, "Gagal: " + ex.getMessage());
        lblStatus.setForeground(Color.RED);
        JOptionPane.showMessageDialog(this, "Terjadi error:\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private Barang bacaForm() {
        String nama = tfNama.getText().trim();
        if (nama.isEmpty() || tfStok.getText().trim().isEmpty() || tfHarga.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field harus diisi");
            return null;
        }
        try {
            int stok = Integer.parseInt(tfStok.getText().trim());
            double harga = Double.parseDouble(tfHarga.getText().trim());
            return new Barang(nama, stok, harga);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Stok dan Harga harus berupa angka");
            return null;
        }
    }

    private void kosongkanForm() {
        tfNama.setText("");
        tfStok.setText("");
        tfHarga.setText("");
        table.clearSelection();
        idTerpilih = -1;
    }
}
