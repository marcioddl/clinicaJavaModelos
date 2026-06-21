package gerado.clinica;

import java.util.List;

public class Medico extends Pessoa {

    private String crm;
    private boolean ativo = true;
    private List<Especialidade> especialidades = new java.util.ArrayList<>();
    private List<GradeHoraria> gradeHoraria = new java.util.ArrayList<>();
    private List<Consulta> consultas = new java.util.ArrayList<>();

    // Getters e Setters
    public String getCrm() {
        return this.crm;
    }

    public void setCrm(String crm) {
        this.crm = crm;
    }

    public boolean isAtivo() {
        return this.ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public List<Especialidade> getEspecialidades() {
        return this.especialidades;
    }

    public void setEspecialidades(List<Especialidade> especialidades) {
        this.especialidades = especialidades;
    }

    public List<GradeHoraria> getGradeHoraria() {
        return this.gradeHoraria;
    }

    public void setGradeHoraria(List<GradeHoraria> gradeHoraria) {
        this.gradeHoraria = gradeHoraria;
    }

    public List<Consulta> getConsultas() {
        return this.consultas;
    }

    public void setConsultas(List<Consulta> consultas) {
        this.consultas = consultas;
    }

}
