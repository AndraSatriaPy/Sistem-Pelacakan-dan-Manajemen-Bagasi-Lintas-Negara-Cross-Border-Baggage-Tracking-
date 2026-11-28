public class BagasiFragile extends Bagasi {
    private static final double TARIF_PER_KG = 60000.0;
    private static final double SURCHARGE_FRAGILE = 175000.0; // Biaya asuransi & bantalan khusus
    private String keteranganIsi;

    public BagasiFragile(String idTag, String namaPenumpang, String nomorPenerbangan,
                         String bandaraAsal, String bandaraTujuan, double berat, String keteranganIsi) throws BagasiException {
        super(idTag, namaPenumpang, nomorPenerbangan, bandaraAsal, bandaraTujuan, berat);
        this.keteranganIsi = (keteranganIsi == null || keteranganIsi.trim().isEmpty())
                ? "Barang Pecah Belah" : keteranganIsi.trim();
    }

    public String getKeteranganIsi() {
        return keteranganIsi;
    }

    @Override
    public double hitungBiayaPenanganan() {
        return SURCHARGE_FRAGILE + (getBerat() * TARIF_PER_KG);
    }

    @Override
    public String getJenisBagasi() {
        return "Fragile";
    }

    @Override
    public String getInstruksiPenanganan() {
        return "PERHATIAN FRAGILE (" + keteranganIsi + "): Jangan ditumpuk! Tempatkan di rak teratas & serahkan manual di area khusus tujuan.";
    }
}