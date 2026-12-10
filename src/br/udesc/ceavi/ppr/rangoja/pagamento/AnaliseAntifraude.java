package br.udesc.ceavi.ppr.rangoja.pagamento;

/** Resultado da análise antifraude. O protocolo só é reconhecido pelo processador do mesmo provedor. */
public record AnaliseAntifraude(String provedor, String protocolo, boolean aprovada, String motivo) {
}
