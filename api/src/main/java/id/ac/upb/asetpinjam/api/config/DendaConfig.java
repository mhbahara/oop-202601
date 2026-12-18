package id.ac.upb.asetpinjam.api.config;

import id.ac.upb.asetpinjam.kontrak.AturanDenda;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** FR-6: strategi denda bisa diganti lewat properti, tanpa menyentuh service. */
@Configuration
public class DendaConfig {

    @Bean
    public AturanDenda aturanDenda(@Value("${denda.aturan:progresif}") String pilihan) {
        return "flat".equalsIgnoreCase(pilihan) ? new DendaFlat() : new DendaProgresif();
    }

    @Bean
    public LayananDenda layananDenda(AturanDenda aturan) {
        return new LayananDenda(aturan);
    }
}
