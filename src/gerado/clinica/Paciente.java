package gerado.clinica;

import java.util.List;

public class Paciente extends Pessoa {

    private String cpf;
    private String historicoClinico;
    private Prontuario prontuario;
    private List<Consulta> consultas;
    private Convenio convenio;

    // Getters e Setters omitidos...
}
