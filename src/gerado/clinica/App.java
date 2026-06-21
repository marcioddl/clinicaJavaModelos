package gerado.clinica;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class App {

    private static List<Paciente> pacientes = new ArrayList<>();
    private static List<Medico> medicos = new ArrayList<>();
    private static List<Consulta> consultas = new ArrayList<>();
    private static Especialidade especialidadePadrao = criarEspecialidadePadrao();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("=== Sistema Clinica (gerado via M2T) ===");
        boolean rodando = true;
        while (rodando) {
            exibirMenu();
            String opcao = scanner.nextLine().trim();
            switch (opcao) {
                case "1": cadastrarPaciente(); break;
                case "2": cadastrarMedico(); break;
                case "3": agendarConsulta(); break;
                case "4": listarPacientes(); break;
                case "5": listarMedicos(); break;
                case "6": listarConsultas(); break;
                case "0": rodando = false; System.out.println("Encerrando..."); break;
                default: System.out.println("Opcao invalida.");
            }
        }
        scanner.close();
    }

    private static void exibirMenu() {
        System.out.println("\n--- Menu ---");
        System.out.println("1 - Cadastrar Paciente");
        System.out.println("2 - Cadastrar Medico");
        System.out.println("3 - Agendar Consulta");
        System.out.println("4 - Listar Pacientes");
        System.out.println("5 - Listar Medicos");
        System.out.println("6 - Listar Consultas");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opcao: ");
    }

    private static Especialidade criarEspecialidadePadrao() {
        Especialidade e = new Especialidade();
        e.setNome("Clinica Geral");
        e.setValorBase(150.0);
        return e;
    }

    private static void cadastrarPaciente() {
        System.out.print("Nome do paciente: ");
        String nome = scanner.nextLine().trim();
        System.out.print("CPF: ");
        String cpf = scanner.nextLine().trim();

        Prontuario prontuario = new Prontuario();
        prontuario.setNumero("PRT-" + String.format("%04d", pacientes.size() + 1));
        prontuario.setDataAbertura("2026-06-20");

        Paciente p = new Paciente();
        p.setNome(nome);
        p.setCpf(cpf);
        p.setProntuario(prontuario);
        pacientes.add(p);
        System.out.println("Paciente cadastrado com sucesso! (id: " + (pacientes.size() - 1) + ")");
    }

    private static void cadastrarMedico() {
        System.out.print("Nome do medico: ");
        String nome = scanner.nextLine().trim();
        System.out.print("CRM: ");
        String crm = scanner.nextLine().trim();

        Medico m = new Medico();
        m.setNome(nome);
        m.setCrm(crm);
        m.setAtivo(true);
        m.getEspecialidades().add(especialidadePadrao);
        medicos.add(m);
        System.out.println("Medico cadastrado com sucesso! (id: " + (medicos.size() - 1) + ")");
    }

    private static void agendarConsulta() {
        if (pacientes.isEmpty() || medicos.isEmpty()) {
            System.out.println("E necessario ter ao menos 1 paciente e 1 medico cadastrados.");
            return;
        }
        listarPacientes();
        System.out.print("Escolha o id do paciente: ");
        int idPaciente = lerInteiro();
        if (idPaciente < 0 || idPaciente >= pacientes.size()) {
            System.out.println("Id de paciente invalido.");
            return;
        }
        listarMedicos();
        System.out.print("Escolha o id do medico: ");
        int idMedico = lerInteiro();
        if (idMedico < 0 || idMedico >= medicos.size()) {
            System.out.println("Id de medico invalido.");
            return;
        }
        System.out.print("Data e hora (ex: 2026-06-20 14:00): ");
        String dataHora = scanner.nextLine().trim();

        Consulta c = new Consulta();
        c.setDataHora(dataHora);
        c.setDuracaoMinutos(30);
        c.setPaciente(pacientes.get(idPaciente));
        c.setMedico(medicos.get(idMedico));
        c.setEspecialidade(especialidadePadrao);
        consultas.add(c);
        System.out.println("Consulta agendada com sucesso!");
    }

    private static void listarPacientes() {
        System.out.println("\n-- Pacientes --");
        if (pacientes.isEmpty()) { System.out.println("(nenhum cadastrado)"); return; }
        for (int i = 0; i < pacientes.size(); i++) {
            Paciente p = pacientes.get(i);
            System.out.println("[" + i + "] " + p.getNome() + " - CPF: " + p.getCpf());
        }
    }

    private static void listarMedicos() {
        System.out.println("\n-- Medicos --");
        if (medicos.isEmpty()) { System.out.println("(nenhum cadastrado)"); return; }
        for (int i = 0; i < medicos.size(); i++) {
            Medico m = medicos.get(i);
            System.out.println("[" + i + "] " + m.getNome() + " - CRM: " + m.getCrm());
        }
    }

    private static void listarConsultas() {
        System.out.println("\n-- Consultas --");
        if (consultas.isEmpty()) { System.out.println("(nenhuma agendada)"); return; }
        for (int i = 0; i < consultas.size(); i++) {
            Consulta c = consultas.get(i);
            System.out.println("[" + i + "] " + c.getDataHora() + " - Paciente: " + c.getPaciente().getNome() + " - Medico: " + c.getMedico().getNome());
        }
    }

    private static int lerInteiro() {
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
