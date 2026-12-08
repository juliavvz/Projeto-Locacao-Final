package br.edu.ifsp.locadora;

public class ItemEquipamento {
    private final String patrimonio;
    private final TipoEquipamento tipo;
    private boolean avariado;

    public ItemEquipamento(String patrimonio, TipoEquipamento tipo, boolean avariado) {
        if (patrimonio == null || patrimonio.isBlank() || tipo == null) throw new IllegalArgumentException("Dados inválidos para o item.");
        this.patrimonio = patrimonio.trim();
        this.tipo = tipo;
        this.avariado = avariado;
    }

    public String getPatrimonio() { return patrimonio; }
    public TipoEquipamento getTipo() { return tipo; }
    public boolean isAvariado() { return avariado; }
    public void registrarAvaria() { avariado = true; }
    public void registrarConservado() { avariado = false; }

    @Override public String toString() {
        return patrimonio + " (" + tipo.getDescricao() + ", " + (avariado ? "AVARIADO" : "disponível") + ")";
    }
}
