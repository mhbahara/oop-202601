package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.model.Aset;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Di profil default, objek yang dikembalikan InMemoryAsetRepository adalah referensi yang sama
 * dengan yang disimpan, jadi perubahan status/kondisi langsung terlihat tanpa penulisan tambahan.
 */
@Component
@Profile("!jdbc")
public class InMemoryAsetPenulis implements AsetPenulis {

    @Override
    public void perbarui(Aset aset) {
        // Tidak ada yang dilakukan: objeknya sudah berubah di memori.
    }
}
