public class BagasiReguler extends Bagasi {
    private static final double BATAS_GRATIS_KG = 20.0;
    private static final double BATAS_MAKSIMAL_REGULER_KG = 32.0;
    private static final double TARIF_KELEBIHAN_PER_KG = 75000.0;
    private static final double BIAYA_ADMIN_INTERNASIONAL = 50000.0;

    public BagasiReguler(String idTag, String namaPenumpang, String nomorPenerbangan,
                         String bandaraAsal, String bandaraTujuan, double berat) throws BagasiException {
        super(idTag, namaPenumpang, nomorPenerbangan, bandaraAsal, bandaraTujuan, berat);
        if (berat > BATAS_MAKSIMAL_REGULER_KG) {
            throw new BagasiException(
                "Berat bagasi reguler (" + berat + " kg) melebihi batas maksimal 32.0 kg. Gunakan kategori Oversize."
            );
        }            
    }

    @Override
    public double hitungBiayaPenanganan() {
        double kelebihanBerat = Math.max(0, getBerat() - BATAS_GRATIS_KG);
        return BIAYA_ADMIN_INTERNASIONAL + (kelebihanBerat * TARIF_KELEBIHAN_PER_KG);
    }

    @Override
    public String getJenisBagasi() {
        return "Reguler";
    }

    @Override
    public String getInstruksiPenanganan() {
        return "Penanganan standar: Muat ke kontainer kargo utama (ULD) sesuai rute transit.";
    }
}