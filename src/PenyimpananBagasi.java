import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class PenyimpananBagasi {
    public static void simpanKeCSV(List<Bagasi> daftarBagasi, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("ID_Tag;Penumpang;Penerbangan;Asal;Tujuan;Jenis;Berat;InfoTambahan;LokasiTerkini;Biaya");
            writer.newLine();

            for (Bagasi b : daftarBagasi) {
                String infoTambahan = "-";
                if (b instanceof BagasiFragile) {
                    infoTambahan = ((BagasiFragile) b).getKeteranganIsi();
                } else if (b instanceof BagasiOversize) {
                    infoTambahan = ((BagasiOversize) b).getDimensiCm();
                }

                String baris = String.join(";",
                        b.getIdTag(),
                        b.getNamaPenumpang().replace(";", ","),
                        b.getNomorPenerbangan(),
                        b.getBandaraAsal(),
                        b.getBandaraTujuan(),
                        b.getJenisBagasi(),
                        String.valueOf(b.getBerat()),
                        infoTambahan.replace(";", ","),
                        b.getLokasiTerkini(),
                        String.format("%.0f", b.hitungBiayaPenanganan())
                );
                writer.write(baris);
                writer.newLine();
            }
        }
    }

    public static List<Bagasi> muatDariCSV(File file) throws IOException, BagasiException {
        List<Bagasi> hasil = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String baris = reader.readLine(); // Lewati baris header
            while ((baris = reader.readLine()) != null) {
                if (baris.isBlank()) continue;
                String[] kolom = baris.split(";");
                if (kolom.length < 9) continue;

                String idTag = kolom[0];
                String penumpang = kolom[1];
                String flight = kolom[2];
                String asal = kolom[3];
                String tujuan = kolom[4];
                String jenis = kolom[5];
                double berat = Double.parseDouble(kolom[6]);
                String infoTambahan = kolom[7];
                String lokasiTersimpan = kolom[8];

                Bagasi b;
                if ("Fragile".equalsIgnoreCase(jenis)) {
                    b = new BagasiFragile(idTag, penumpang, flight, asal, tujuan, berat, infoTambahan);
                } else if ("Oversize".equalsIgnoreCase(jenis)) {
                    b = new BagasiOversize(idTag, penumpang, flight, asal, tujuan, berat, infoTambahan);
                } else {
                    b = new BagasiReguler(idTag, penumpang, flight, asal, tujuan, berat);
                }

                // Pulihkan posisi checkpoint terakhir jika bukan tahap awal
                if (!Bagasi.TAHAPAN_LOKASI[0].equalsIgnoreCase(lokasiTersimpan)) {
                    b.perbaruiLokasi(lokasiTersimpan);
                }
                hasil.add(b);
            }
        }
        return hasil;
    }
}