package dao;
import java.math.BigDecimal;
import java.math.RoundingMode;

public record Akad(BigDecimal bunga, BigDecimal total, BigDecimal angsuran) {
    // Tarif flat sekali untuk seluruh akad, sesuai pilihan tenor Sabil.
    public static int tarif(int bulan) {
        return switch (bulan) {
            case 12 -> 6;
            case 24 -> 12;
            case 36 -> 18;
            case 48, 60 -> 24;
            default -> throw new IllegalArgumentException("Pilih tenor 1 sampai 5 tahun.");
        };
    }
    public static Akad hitung(BigDecimal pokok, int bulan, BigDecimal tarif) {
        if (pokok.signum() <= 0 || pokok.scale() > 2 || pokok.precision()-pokok.scale()>13
                || tarif.compareTo(BigDecimal.valueOf(tarif(bulan)))!=0)
            throw new IllegalArgumentException("Periksa nominal dan bunga sesuai tenor.");
        var bunga = pokok.multiply(tarif)
                .movePointLeft(2).setScale(2,RoundingMode.HALF_UP);
        var total = pokok.add(bunga);
        var cicilan = total.divide(BigDecimal.valueOf(bulan),2,RoundingMode.HALF_UP);
        if (cicilan.signum()==0 || cicilan.multiply(BigDecimal.valueOf(bulan-1)).compareTo(total)>=0)
            throw new IllegalArgumentException("Nominal terlalu kecil untuk tenor ini.");
        return new Akad(bunga,total,cicilan);
    }
}
