package gerado.clinica;

import java.util.List;

public class Consulta {

    private String dataHora;
    private int duracaoMinutos;
    private String status;
    private String observacoes;
    private Medico medico;
    private Paciente paciente;
    private Especialidade especialidade;
    private RegistroProntuario prontuarioRegistro;
    private List<ReceitaMedica> receitas;
    private List<SolicitacaoExame> solicitacoesExame;
    private Pagamento pagamento;

    // Getters e Setters omitidos...
}
