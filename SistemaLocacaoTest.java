package br.edu.ifsp.locadora;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import org.junit.jupiter.api.Test;

class SistemaLocacaoTest {
    @Test void liberaDevolveNoRodizioECalculaValor() {
        SistemaLocacao s = new SistemaLocacao();
        TipoEquipamento t = s.cadastrarTipo("Datashow", new BigDecimal("100.00"));
        s.cadastrarItem(t.getId(), "P-01", false);
        s.cadastrarItem(t.getId(), "P-02", false);
        ContratoLocacao c = s.registrarContrato("Cliente", LocalDate.of(2026,1,1), LocalDate.of(2026,1,3), Map.of(t.getId(), 1));
        s.liberarContrato(c.getNumero());
        assertEquals("P-01", c.getPilhaItens().peek().getPatrimonio());
        assertEquals(new BigDecimal("200.00"), s.devolverContrato(c.getNumero(), Map.of()));
        assertEquals("P-02", t.retirarDisponivel().getPatrimonio());
        assertTrue(s.listarContratos().isEmpty());
    }

    @Test void itemAvariadoNaoFicaDisponivelAposDevolucao() {
        SistemaLocacao s = new SistemaLocacao();
        TipoEquipamento t = s.cadastrarTipo("Impressora", new BigDecimal("50"));
        s.cadastrarItem(t.getId(), "P-01", false);
        ContratoLocacao c = s.registrarContrato("Cliente", LocalDate.now(), LocalDate.now(), Map.of(t.getId(), 1));
        s.liberarContrato(c.getNumero());
        s.devolverContrato(c.getNumero(), Map.of("P-01", true));
        assertEquals(0, t.getQuantidadeDisponivel());
    }
}
