import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Bagasi extends KargoBandara {
    // Daftar tahapan standar pergerakan bagasi lintas negara
    public static final String[] TAHAPAN_LOKASI = {
        "Konter Check-In",
        "Pemindaian Keamanan (X-Ray & Bea Cukai)",
        "Lambung Pesawat (In-Transit)",
        "Conveyor Belt Bandara Tujuan"
    };
    

    private String idTag;
    private String namaPenumpang;
    private String nomorPenerbangan;
    private String bandaraAsal;
    private String bandaraTujuan;
    private double berat; // dalam kg

    // ENCAPSULATION: Disembunyikan dengan access modifier private
    private String lokasiTerkini;
    private List<String> riwayatPelacakan;

    public Bagasi(String idTag, String namaPenumpang, String nomorPenerbangan,
                  String bandaraAsal, String bandaraTujuan, double berat) throws BagasiException {
        super(ekstrakKodeMaskapai(nomorPenerbangan));

        // 2. Assertion untuk memastikan invarian internal saat pengujian (-ea)
        assert TAHAPAN_LOKASI != null && TAHAPAN_LOKASI.length == 4 : "Konfigurasi tahapan lokasi tidak valid";

        this.idTag = idTag.toUpperCase();
        this.namaPenumpang = namaPenumpang;
        this.nomorPenerbangan = nomorPenerbangan.toUpperCase();
        this.bandaraAsal = bandaraAsal.toUpperCase();
        this.bandaraTujuan = bandaraTujuan.toUpperCase();
        this.berat = berat;
        this.riwayatPelacakan = new ArrayList<>();

        // Status awal otomatis saat objek bagasi dibuat di heap memory
        perbaruiLokasi(TAHAPAN_LOKASI[0]);
    }

    

    private static String ekstrakKodeMaskapai(String nomorPenerbangan) {
        if (nomorPenerbangan != null && nomorPenerbangan.contains("-")) {
            return nomorPenerbangan.split("-")[0].toUpperCase();
        }
        return "INTL";
    }

    // Getter terkontrol untuk membaca lokasiTerkini
    public synchronized String getLokasiTerkini() {
        return lokasiTerkini;
    }

    // Setter terkontrol untuk memvalidasi & mencatat setiap perubahan lokasi bagasi
    public synchronized boolean perbaruiLokasi(String lokasiBaru) {
        assert lokasiBaru != null && !lokasiBaru.isBlank() : "Lokasi baru tidak boleh null atau kosong";
        for (String tahapValid : TAHAPAN_LOKASI) {
            if (tahapValid.equalsIgnoreCase(lokasiBaru)) {
                this.lokasiTerkini = tahapValid;
                String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));
                riwayatPelacakan.add("[" + waktu + "] -> " + tahapValid);
                return true;
            }
        }
        return false;
    }

    // Memajukan bagasi ke checkpoint berikutnya secara berurutan
    public synchronized boolean lanjutTahapBerikutnya() {
        for (int i = 0; i < TAHAPAN_LOKASI.length - 1; i++) {
            if (TAHAPAN_LOKASI[i].equals(this.lokasiTerkini)) {
                return perbaruiLokasi(TAHAPAN_LOKASI[i + 1]);
            }
        }
        return false;
    }

    public synchronized List<String> getRiwayatPelacakan() {
        return Collections.unmodifiableList(new ArrayList<>(riwayatPelacakan));
    }

    // Getter atribut dasar
    public String getIdTag() { return idTag; }
    public String getNamaPenumpang() { return namaPenumpang; }
    public String getNomorPenerbangan() { return nomorPenerbangan; }
    public String getBandaraAsal() { return bandaraAsal; }
    public String getBandaraTujuan() { return bandaraTujuan; }
    public double getBerat() { return berat; }
}