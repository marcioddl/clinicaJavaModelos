package gerado.clinica;

import java.util.List;

public class Consulta {

    private String dataHora;
    private int duracaoMinutos = 30;
    private String status = "AGENDADA";
    private String observacoes;
    private Medico medico;
    private Paciente paciente;
    private Especialidade especialidade;
    private RegistroProntuario prontuarioRegistro;
    private List<ReceitaMedica> receitas = new java.util.ArrayList<>();
    private List<SolicitacaoExame> solicitacoesExame = new java.util.ArrayList<>();
    private Pagamento pagamento;

    // Getters e Setters
    public String getDataHora() {
        return this.dataHora;
    }

    public void setDataHora(String dataHora) {
        this.dataHora = dataHora;
    }

    public int getDuracaoMinutos() {
        return this.duracaoMinutos;
    }

    public void setDuracaoMinutos(int duracaoMinutos) {
        this.duracaoMinutos = duracaoMinutos;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getObservacoes() {
        return this.observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public Medico getMedico() {
        return this.medico;
    }

    public void setMedico(Medico medico) {
        this.medico = medico;
    }

    public Paciente getPaciente() {
        return this.paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public Especialidade getEspecialidade() {
        return this.especialidade;
    }

    public void setEspecialidade(Especialidade especialidade) {
        this.especialidade = especialidade;
    }

    public RegistroProntuario getProntuarioRegistro() {
        return this.prontuarioRegistro;
    }

    public void setProntuarioRegistro(RegistroProntuario prontuarioRegistro) {
        this.prontuarioRegistro = prontuarioRegistro;
    }

    public List<ReceitaMedica> getReceitas() {
        return this.receitas;
    }

    public void setReceitas(List<ReceitaMedica> receitas) {
        this.receitas = receitas;
    }

    public List<SolicitacaoExame> getSolicitacoesExame() {
        return this.solicitacoesExame;
    }

    public void setSolicitacoesExame(List<SolicitacaoExame> solicitacoesExame) {
        this.solicitacoesExame = solicitacoesExame;
    }

    public Pagamento getPagamento() {
        return this.pagamento;
    }

    public void setPagamento(Pagamento pagamento) {
        this.pagamento = pagamento;
    }

}
