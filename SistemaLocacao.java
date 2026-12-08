package br.edu.ifsp.locadora;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SistemaLocacao {
    private final Map<Integer, TipoEquipamento> tipos = new LinkedHashMap<>();
    private final Map<Integer, ContratoLocacao> contratos = new LinkedHashMap<>();
    private int proximoTipo = 1;
    private int proximoContrato = 1;

    public TipoEquipamento cadastrarTipo(String descricao, BigDecimal diaria) {
        TipoEquipamento tipo = new TipoEquipamento(proximoTipo++, descricao, diaria); tipos.put(tipo.getId(), tipo); return tipo;
    }
    public ItemEquipamento cadastrarItem(int idTipo, String patrimonio, boolean avariado) {
        TipoEquipamento tipo = exigirTipo(idTipo);
        if (tipos.values().stream().flatMap(t -> t.getItens().stream()).anyMatch(i -> i.getPatrimonio().equalsIgnoreCase(patrimonio)))
            throw new IllegalArgumentException("Já existe item com este patrimônio.");
        ItemEquipamento item = new ItemEquipamento(patrimonio, tipo, avariado); tipo.adicionarItem(item); return item;
    }
    public ContratoLocacao registrarContrato(String cliente, LocalDate saida, LocalDate retorno, Map<Integer, Integer> pedidos) {
        ContratoLocacao contrato = new ContratoLocacao(proximoContrato++, cliente, saida, retorno);
        pedidos.forEach((id, qtd) -> contrato.adicionarNecessidade(exigirTipo(id), qtd));
        if (contrato.getNecessidades().isEmpty()) throw new IllegalArgumentException("O contrato precisa de ao menos um tipo.");
        contratos.put(contrato.getNumero(), contrato); return contrato;
    }
    public ContratoLocacao liberarContrato(int numero) {
        ContratoLocacao contrato = exigirContrato(numero);
        if (contrato.getStatus() != ContratoLocacao.Status.SOLICITADO) throw new IllegalStateException("Contrato já liberado.");
        contrato.getNecessidades().forEach((tipo, qtd) -> { if (tipo.getQuantidadeDisponivel() < qtd) throw new IllegalStateException("Estoque insuficiente para " + tipo.getDescricao()); });
        contrato.getNecessidades().forEach((tipo, qtd) -> { for (int i = 0; i < qtd; i++) contrato.empilharItem(tipo.retirarDisponivel()); });
        contrato.liberar(); return contrato;
    }
    public BigDecimal devolverContrato(int numero, Map<String, Boolean> avarias) {
        ContratoLocacao contrato = exigirContrato(numero);
        if (contrato.getStatus() != ContratoLocacao.Status.LIBERADO) throw new IllegalStateException("Contrato ainda não foi liberado.");
        while (!contrato.getPilhaItens().isEmpty()) {
            ItemEquipamento item = contrato.retirarItemDaPilha();
            if (Boolean.TRUE.equals(avarias.get(item.getPatrimonio()))) item.registrarAvaria(); else item.registrarConservado();
            item.getTipo().devolver(item);
        }
        BigDecimal valor = contrato.calcularValor(); contrato.finalizar(valor); contratos.remove(numero); return valor;
    }
    public TipoEquipamento exigirTipo(int id) { TipoEquipamento tipo = tipos.get(id); if (tipo == null) throw new IllegalArgumentException("Tipo não encontrado."); return tipo; }
    public ContratoLocacao exigirContrato(int numero) { ContratoLocacao c = contratos.get(numero); if (c == null) throw new IllegalArgumentException("Contrato não encontrado."); return c; }
    public List<TipoEquipamento> listarTipos() { return Collections.unmodifiableList(new ArrayList<>(tipos.values())); }
    public List<ContratoLocacao> listarContratos() { return Collections.unmodifiableList(new ArrayList<>(contratos.values())); }
    public List<ContratoLocacao> listarContratosLiberados() { return contratos.values().stream().filter(c -> c.getStatus() == ContratoLocacao.Status.LIBERADO).toList(); }
}
