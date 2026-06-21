package gerado.clinica;

import java.util.List;

public class Paciente extends Pessoa {

    private String cpf;
    private String historicoClinico;
    private Prontuario prontuario;
    private List<Consulta> consultas = new java.util.ArrayList<>();
    private Convenio convenio;

    // Getters e Setters
    public String getCpf() {
        return this.cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public String getHistoricoClinico() {
        return this.historicoClinico;
    }

    public void setHistoricoClinico(String historicoClinico) {
        this.historicoClinico = historicoClinico;
    }

    public Prontuario getProntuario() {
        return this.prontuario;
    }

    public void setProntuario(Prontuario prontuario) {
        this.prontuario = prontuario;
    }

    public List<Consulta> getConsultas() {
        return this.consultas;
    }

    public void setConsultas(List<Consulta> consultas) {
        this.consultas = consultas;
    }

    public Convenio getConvenio() {
        return this.convenio;
    }

    public void setConvenio(Convenio convenio) {
        this.convenio = convenio;
    }

}
