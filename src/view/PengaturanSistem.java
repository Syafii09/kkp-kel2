package view;

import dao.PengaturanDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

public final class PengaturanSistem {
    private static final PengaturanDAO DAO = new PengaturanDAO();

    private PengaturanSistem() {
    }

    public static Data muat() {
        try {
            PengaturanDAO.Data data = DAO.getKonfigurasi();
            return new Data(data.namaKoperasi(), data.alamat(), data.noTelepon(), data.email(),
                            data.mataUang(), data.persenBunga(), data.simpananWajib());
        } catch (SQLException | RuntimeException ex) {
            return Data.defaultData();
        }
    }

    public static void simpan(String mataUang, BigDecimal persenBunga, BigDecimal simpananWajib) throws SQLException {
        DAO.simpanKonfigurasi(mataUang, persenBunga, simpananWajib);
    }

    public static void simpanProfile(String namaKoperasi, String alamat, String noTelepon, String email,
                                     String mataUang, BigDecimal persenBunga, BigDecimal simpananWajib) throws SQLException {
        DAO.simpanKonfigurasi(namaKoperasi, alamat, noTelepon, email, mataUang, persenBunga, simpananWajib);
    }

    public static BigDecimal nominalTransaksi(String value) {
        if (value == null) return BigDecimal.ZERO;
        String teks = value.trim().replaceFirst("(?i)^Rp\\s*", "");
        if (teks.matches("[0-9]+\\.[0-9]{1,2}")) return new BigDecimal(teks);
        if (!teks.matches("(?:[0-9]+|[0-9]{1,3}(?:\\.[0-9]{3})+)(?:,[0-9]{1,2})?"))
            return BigDecimal.ZERO;
        return new BigDecimal(teks.replace(".", "").replace(',', '.'));
    }

    public static BigDecimal parseNominal(String value) {
        if (value == null || value.isBlank()) {
            return BigDecimal.ZERO;
        }

        String cleaned = value
                .replace("Rp", "")
                .replace("rp", "")
                .replace("$", "")
                .replace("RM", "")
                .replace("rm", "")
                .replace(".", "")
                .replace(",", ".")
                .trim();

        try {
            return new BigDecimal(cleaned);
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    public static String formatUang(BigDecimal value) {
        return formatUang(value, muat().mataUang());
    }

    public static String formatUang(BigDecimal value, String mataUang) {
        BigDecimal angka = value == null ? BigDecimal.ZERO : value;
        NumberFormat format = NumberFormat.getNumberInstance(Locale.of("id", "ID"));
        format.setMaximumFractionDigits(2);

        String prefix = switch (mataUang == null ? "" : mataUang) {
            case "Dolar Amerika($)" -> "$";
            case "Ringgit(RM)" -> "RM";
            default -> "Rp";
        };

        return prefix + " " + format.format(angka);
    }

    public record Data(String namaKoperasi, String alamat, String noTelepon, String email,
                       String mataUang, BigDecimal persenBunga, BigDecimal simpananWajib) {
        public Data {
            namaKoperasi  = namaKoperasi == null || namaKoperasi.isBlank() ? "Koperasi Raya Abadi Saudara" : namaKoperasi;
            mataUang      = mataUang == null || mataUang.isBlank() ? "Rupiah(Rp)" : mataUang;
            persenBunga   = persenBunga == null ? BigDecimal.ZERO : persenBunga;
            simpananWajib = simpananWajib == null ? BigDecimal.ZERO : simpananWajib;
        }

        public static Data defaultData() {
            return new Data("Koperasi Raya Abadi Saudara", null, null, null,
                            "Rupiah(Rp)", BigDecimal.ZERO, BigDecimal.ZERO);
        }
    }
}
