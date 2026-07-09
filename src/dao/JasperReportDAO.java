package dao;

import koneksi.Koneksi;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import utils.LogoManager;

public class JasperReportDAO {

    private static String getSimbolMataUang() {
        try {
            PengaturanDAO.Data konfigurasi = new PengaturanDAO().getKonfigurasi();
            return simbolDariMataUang(konfigurasi.mataUang());
        } catch (SQLException | RuntimeException ex) {
            return "Rp";
        }
    }

    private static String simbolDariMataUang(String mataUang) {
        return switch (mataUang == null ? "" : mataUang) {
            case "Dolar Amerika($)" -> "$";
            case "Ringgit(RM)"      -> "RM";
            default                 -> "Rp";
        };
    }

    public Object buatLaporan(InputStream reportStream) throws Exception {
        return buatLaporan(reportStream, new HashMap<>());
    }

    public Object buatLaporan(InputStream reportStream, Map<String, Object> parameter) throws Exception {
        if (reportStream == null) {
            throw new IllegalArgumentException("File report tidak ditemukan.");
        }

        Map<String, Object> parameterReport = new HashMap<>(parameter);
        parameterReport.putIfAbsent("LOGO_IMAGE", LogoManager.getUrl(getClass()));
        parameterReport.putIfAbsent("SIMBOL_MATA_UANG", getSimbolMataUang());

        Class<?> compileManagerClass = Class.forName("net.sf.jasperreports.engine.JasperCompileManager");
        Class<?> jasperReportClass = Class.forName("net.sf.jasperreports.engine.JasperReport");
        Class<?> fillManagerClass = Class.forName("net.sf.jasperreports.engine.JasperFillManager");
        Method compileReport = compileManagerClass.getMethod("compileReport", InputStream.class);
        Method fillReport = fillManagerClass.getMethod(
                "fillReport",
                jasperReportClass,
                Map.class,
                Connection.class
        );

        try (Connection connection = Koneksi.getConnection()) {
            try {
                Object jasperReport = compileReport.invoke(null, reportStream);
                return fillReport.invoke(null, jasperReport, parameterReport, connection);
            } catch (InvocationTargetException ex) {
                Throwable cause = ex.getCause();
                throw new Exception(cause == null ? ex.getMessage() : pesanException(cause), cause == null ? ex : cause);
            }
        }
    }

    public Object buatLaporanAnggota(InputStream reportStream) throws Exception {
        return buatLaporan(reportStream);
    }

    public Object buatLaporanSimpanan(InputStream reportStream) throws Exception {
        return buatLaporan(reportStream);
    }

    private String pesanException(Throwable throwable) {
        String message = throwable.getMessage();
        if (message == null || message.isBlank()) {
            return throwable.getClass().getName();
        }
        return throwable.getClass().getName() + ": " + message;
    }
}
