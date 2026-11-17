public abstract class KargoBandara {
    protected String kodeMaskapai;

    public KargoBandara(String kodeMaskapai) {
        this.kodeMaskapai = kodeMaskapai;
    }

    public String getKodeMaskapai() {
        return kodeMaskapai;
    }

    // Metode abstrak yang wajib diimplementasikan secara spesifik oleh setiap jenis bagasi
    public abstract double hitungBiayaPenanganan();

    public abstract String getJenisBagasi();

    public abstract String getInstruksiPenanganan();
}