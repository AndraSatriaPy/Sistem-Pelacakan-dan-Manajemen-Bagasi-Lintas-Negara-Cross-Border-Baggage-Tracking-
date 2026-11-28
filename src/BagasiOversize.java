public class BagasiOversize extends Bagasi {
    private static final double TARIF_PER_KG = 85000.0;
    private static final double SURCHARGE_OVERSIZE = 250000.0; // Biaya alat angkut khusus (forklift/special belt)
    private String dimensiCm;

    public BagasiOversize(String idTag, String namaPenumpang, String nomorPenerbangan,
                          String bandaraAsal, String bandaraTujuan, double berat, String dimensiCm) throws BagasiException {
        super(idTag, namaPenumpang, nomorPenerbangan, bandaraAsal, bandaraTujuan, berat);
        this.dimensiCm = (dimensiCm == null || dimensiCm.trim().isEmpty())
                ? "> 158 cm (Total P+L+T)" : dimensiCm.trim();
    }

    public String getDimensiCm() {
        return dimensiCm;
    }

    @Override
    public double hitungBiayaPenanganan() {
        return SURCHARGE_OVERSIZE + (getBerat() * TARIF_PER_KG);
    }

    @Override
    public String getJenisBagasi() {
        return "Oversize";
    }

    @Override
    public String getInstruksiPenanganan() {
        return "OVERSIZE KARGO (Dimensi: " + dimensiCm + "): Gunakan jalur pemindaian X-Ray kargo besar & muat terpisah di kompartemen bulk pesawat.";
    }
}