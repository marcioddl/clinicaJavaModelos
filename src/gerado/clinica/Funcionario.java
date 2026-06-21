package gerado.clinica;

import java.util.List;

public class Funcionario extends Pessoa {

    private String matricula;
    private String cargo;

    // Getters e Setters
    public String getMatricula() {
        return this.matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getCargo() {
        return this.cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

}
