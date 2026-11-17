import java.util.ArrayList;
import java.util.List;

public class ManajemenBagasi {
    private List<Bagasi> daftarBagasi;

    public ManajemenBagasi() {
        this.daftarBagasi = new ArrayList<>();
    }

    public boolean tambahBagasi(Bagasi bagasiBaru) {
        if (cariBagasi(bagasiBaru.getIdTag()) != null) {
            return false; // ID Tag sudah terdaftar
        }
        daftarBagasi.add(bagasiBaru);
        return true;
    }

    public List<Bagasi> getSemuaBagasi() {
        return new ArrayList<>(daftarBagasi);
    }

    // COMPILE-TIME POLYMORPHISM (Method Overloading #1):
    // Mencari satu bagasi spesifik berdasarkan Nomor Tag unik
    public Bagasi cariBagasi(String nomorTag) {
        if (nomorTag == null) return null;
        String target = nomorTag.trim();
        for (Bagasi b : daftarBagasi) {
            if (b.getIdTag().equalsIgnoreCase(target)) {
                return b;
            }
        }
        return null;
    }

    // COMPILE-TIME POLYMORPHISM (Method Overloading #2):
    // Mencari seluruh bagasi milik penumpang tertentu pada nomor penerbangan tertentu
    public List<Bagasi> cariBagasi(String namaPenumpang, String nomorPenerbangan) {
        List<Bagasi> hasil = new ArrayList<>();
        if (namaPenumpang == null || nomorPenerbangan == null) return hasil;

        String targetNama = namaPenumpang.trim().toLowerCase();
        String targetFlight = nomorPenerbangan.trim().toLowerCase();

        for (Bagasi b : daftarBagasi) {
            boolean cocokNama = b.getNamaPenumpang().toLowerCase().contains(targetNama);
            boolean cocokFlight = b.getNomorPenerbangan().toLowerCase().equals(targetFlight);
            if (cocokNama && cocokFlight) {
                hasil.add(b);
            }
        }
        return hasil;
    }
}