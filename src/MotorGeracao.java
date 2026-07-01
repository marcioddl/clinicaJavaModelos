import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.*;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.ResourceSet;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.emf.ecore.xmi.impl.EcoreResourceFactoryImpl;
import org.eclipse.emf.ecore.xmi.impl.XMIResourceFactoryImpl;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class MotorGeracao {

    public static void main(String[] args) {
        ResourceSet resourceSet = new ResourceSetImpl();
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("ecore", new EcoreResourceFactoryImpl());
        resourceSet.getResourceFactoryRegistry().getExtensionToFactoryMap().put("xmi", new XMIResourceFactoryImpl());

        try {
            Resource ecoreResource = resourceSet.getResource(URI.createFileURI("clinica.ecore"), true);
            EPackage ePackage = (EPackage) ecoreResource.getContents().get(0);
            EPackage.Registry.INSTANCE.put(ePackage.getNsURI(), ePackage);

            File outputDir = new File("src/gerado/clinica");
            if (!outputDir.exists()) outputDir.mkdirs();

            for (EClassifier classifier : ePackage.getEClassifiers()) {
                if (classifier instanceof EClass) {
                    gerarClasseJava((EClass) classifier, outputDir);
                }
            }

            gerarScriptSQL(ePackage, outputDir);

            gerarConfiguracao(outputDir);
            
            gerarPSM(ePackage, outputDir);

            for (EClassifier classifier : ePackage.getEClassifiers()) {
                if (classifier instanceof EClass) {
                    gerarClasseJava((EClass) classifier, outputDir);
                }
            }
            
            //gerarApp(outputDir);
            
            System.out.println("Transformação M2T concluída! Java, SQL, Config e App gerados na pasta: " + outputDir.getPath());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //gerar psm
    private static void gerarPSM(EPackage ePackage, File outputDir) throws IOException {
        StringBuilder psm = new StringBuilder();
        psm.append("# PSM (Platform Specific Model) — gerado a partir do PIM (clinica.ecore)\n");
        psm.append("# Plataforma alvo: Java + JPA/SQL\n\n");

        for (EClassifier classifier : ePackage.getEClassifiers()) {
            if (classifier instanceof EClass) {
                EClass eClass = (EClass) classifier;
                psm.append("classe ").append(eClass.getName())
                   .append(eClass.isAbstract() ? " (abstrata)" : "").append(" {\n");

                for (EStructuralFeature feature : eClass.getEStructuralFeatures()) {
                    if (feature instanceof EAttribute) {
                        EAttribute attr = (EAttribute) feature;
                        String tipoJava = mapearTipoJava(attr.getEType().getName());
                        String tipoSQL = mapearTipoSQL(attr.getEType().getName());
                        psm.append("    ").append(feature.getName())
                           .append(" : java=").append(tipoJava)
                           .append(", sql=").append(tipoSQL).append("\n");
                    } else if (feature instanceof EReference) {
                        EReference ref = (EReference) feature;
                        String tipo = ref.isMany()
                            ? "List<" + ref.getEReferenceType().getName() + ">"
                            : ref.getEReferenceType().getName();
                        psm.append("    ").append(feature.getName())
                           .append(" : referencia=").append(tipo).append("\n");
                    }
                }
                psm.append("}\n\n");
            }
        }

        FileWriter writer = new FileWriter(new File(outputDir, "psm.txt"));
        writer.write(psm.toString());
        writer.close();
    }
    
    
    private static void gerarClasseJava(EClass eClass, File outputDir) throws IOException {
        StringBuilder sb = new StringBuilder();
        String className = eClass.getName();
        
        sb.append("package gerado.clinica;\n\n");
        sb.append("import java.util.List;\n\n");
        
        String extendsClause = "";
        if (!eClass.getESuperTypes().isEmpty()) {
            extendsClause = " extends " + eClass.getESuperTypes().get(0).getName();
        }

        sb.append("public ").append(eClass.isAbstract() ? "abstract " : "").append("class ").append(className).append(extendsClause).append(" {\n\n");

        for (EStructuralFeature feature : eClass.getEStructuralFeatures()) {
            if (feature instanceof EAttribute) {
                EAttribute attr = (EAttribute) feature;
                String type = mapearTipoJava(attr.getEType().getName());
                String valorPadrao = formatarValorPadrao(type, attr.getDefaultValueLiteral());
                sb.append("    private ").append(type).append(" ").append(feature.getName());
                if (valorPadrao != null) {
                    sb.append(" = ").append(valorPadrao);
                }
                sb.append(";\n");
            } else if (feature instanceof EReference) {
                EReference ref = (EReference) feature;
                String type = ref.getEReferenceType().getName();
                if (ref.isMany()) {
                    sb.append("    private List<").append(type).append("> ").append(feature.getName()).append(" = new java.util.ArrayList<>();\n");
                } else {
                    sb.append("    private ").append(type).append(" ").append(feature.getName()).append(";\n");
                }
            }
        }

        sb.append("\n    // Getters e Setters\n");
        for (EStructuralFeature feature : eClass.getEStructuralFeatures()) {
            String nomeCampo = feature.getName();
            String nomeMetodo = Character.toUpperCase(nomeCampo.charAt(0)) + nomeCampo.substring(1);
            String type;

            if (feature instanceof EAttribute) {
                type = mapearTipoJava(((EAttribute) feature).getEType().getName());
            } else {
                EReference ref = (EReference) feature;
                String refType = ref.getEReferenceType().getName();
                type = ref.isMany() ? "List<" + refType + ">" : refType;
            }

            String getterPrefix = type.equals("boolean") ? "is" : "get";
            sb.append("    public ").append(type).append(" ").append(getterPrefix).append(nomeMetodo).append("() {\n");
            sb.append("        return this.").append(nomeCampo).append(";\n");
            sb.append("    }\n\n");

            sb.append("    public void set").append(nomeMetodo).append("(").append(type).append(" ").append(nomeCampo).append(") {\n");
            sb.append("        this.").append(nomeCampo).append(" = ").append(nomeCampo).append(";\n");
            sb.append("    }\n\n");
        }

        sb.append("}\n");

        FileWriter writer = new FileWriter(new File(outputDir, className + ".java"));
        writer.write(sb.toString());
        writer.close();
    }

    private static void gerarScriptSQL(EPackage ePackage, File outputDir) throws IOException {
        StringBuilder sql = new StringBuilder();
        sql.append("-- Script de criação do banco de dados (Gerado via M2T)\n\n");

        for (EClassifier classifier : ePackage.getEClassifiers()) {
            if (classifier instanceof EClass && !((EClass) classifier).isAbstract()) {
                EClass eClass = (EClass) classifier;
                sql.append("CREATE TABLE ").append(eClass.getName().toLowerCase()).append(" (\n");
                sql.append("    id INT AUTO_INCREMENT PRIMARY KEY,\n");

                for (EStructuralFeature feature : eClass.getEStructuralFeatures()) {
                    if (feature instanceof EAttribute) {
                        String dbType = mapearTipoSQL(((EAttribute) feature).getEType().getName());
                        sql.append("    ").append(feature.getName().toLowerCase()).append(" ").append(dbType).append(",\n");
                    }
                }
                sql.setLength(sql.length() - 2); 
                sql.append("\n);\n\n");
            }
        }

        FileWriter writer = new FileWriter(new File(outputDir, "schema.sql"));
        writer.write(sql.toString());
        writer.close();
    }

    private static void gerarConfiguracao(File outputDir) throws IOException {
        StringBuilder config = new StringBuilder();
        config.append("# Configurações do Sistema Clínica (Gerado via M2T)\n");
        config.append("server.port=8080\n");
        config.append("spring.datasource.url=jdbc:mysql://localhost:3306/clinica_db\n");
        config.append("spring.datasource.username=root\n");
        config.append("spring.datasource.password=admin\n");
        config.append("spring.jpa.hibernate.ddl-auto=update\n");

        FileWriter writer = new FileWriter(new File(outputDir, "application.properties"));
        writer.write(config.toString());
        writer.close();
    }


    private static String formatarValorPadrao(String tipoJava, String defaultValueLiteral) {
        if (defaultValueLiteral == null || defaultValueLiteral.isEmpty()) {
            return null;
        }
        switch (tipoJava) {
            case "String":
                return "\"" + defaultValueLiteral.replace("\"", "\\\"") + "\"";
            case "boolean":
                return defaultValueLiteral;
            case "int":
                return defaultValueLiteral;
            case "double":
                return defaultValueLiteral + "d";
            default:
                return "\"" + defaultValueLiteral + "\"";
        }
    }

    //recebe string ecore e retrona com termos em java
    private static String mapearTipoJava(String ecoreType) {
        switch (ecoreType) {
            case "EString": return "String";
            case "EInt": return "int";
            case "EDouble": return "double";
            case "EBoolean": return "boolean";
            default: return "String";
        }
    }

    private static String mapearTipoSQL(String ecoreType) {
        switch (ecoreType) {
            case "EString": return "VARCHAR(255)";
            case "EInt": return "INT";
            case "EDouble": return "DECIMAL(10,2)";
            case "EBoolean": return "BOOLEAN";
            default: return "VARCHAR(255)";
        }
    }
    
    private static void gerarApp(File outputDir) throws IOException {
        StringBuilder sb = new StringBuilder();

        sb.append("package gerado.clinica;\n\n");
        sb.append("import java.util.ArrayList;\n");
        sb.append("import java.util.List;\n");
        sb.append("import java.util.Scanner;\n\n");

        sb.append("public class App {\n\n");
        sb.append("    private static List<Paciente> pacientes = new ArrayList<>();\n");
        sb.append("    private static List<Medico> medicos = new ArrayList<>();\n");
        sb.append("    private static List<Consulta> consultas = new ArrayList<>();\n");
        sb.append("    private static Especialidade especialidadePadrao = criarEspecialidadePadrao();\n");
        sb.append("    private static Scanner scanner = new Scanner(System.in);\n\n");

        sb.append("    public static void main(String[] args) {\n");
        sb.append("        System.out.println(\"=== Sistema Clinica (gerado via M2T) ===\");\n");
        sb.append("        boolean rodando = true;\n");
        sb.append("        while (rodando) {\n");
        sb.append("            exibirMenu();\n");
        sb.append("            String opcao = scanner.nextLine().trim();\n");
        sb.append("            switch (opcao) {\n");
        sb.append("                case \"1\": cadastrarPaciente(); break;\n");
        sb.append("                case \"2\": cadastrarMedico(); break;\n");
        sb.append("                case \"3\": agendarConsulta(); break;\n");
        sb.append("                case \"4\": listarPacientes(); break;\n");
        sb.append("                case \"5\": listarMedicos(); break;\n");
        sb.append("                case \"6\": listarConsultas(); break;\n");
        sb.append("                case \"0\": rodando = false; System.out.println(\"Encerrando...\"); break;\n");
        sb.append("                default: System.out.println(\"Opcao invalida.\");\n");
        sb.append("            }\n");
        sb.append("        }\n");
        sb.append("        scanner.close();\n");
        sb.append("    }\n\n");

        sb.append("    private static void exibirMenu() {\n");
        sb.append("        System.out.println(\"\\n--- Menu ---\");\n");
        sb.append("        System.out.println(\"1 - Cadastrar Paciente\");\n");
        sb.append("        System.out.println(\"2 - Cadastrar Medico\");\n");
        sb.append("        System.out.println(\"3 - Agendar Consulta\");\n");
        sb.append("        System.out.println(\"4 - Listar Pacientes\");\n");
        sb.append("        System.out.println(\"5 - Listar Medicos\");\n");
        sb.append("        System.out.println(\"6 - Listar Consultas\");\n");
        sb.append("        System.out.println(\"0 - Sair\");\n");
        sb.append("        System.out.print(\"Escolha uma opcao: \");\n");
        sb.append("    }\n\n");

        sb.append("    private static Especialidade criarEspecialidadePadrao() {\n");
        sb.append("        Especialidade e = new Especialidade();\n");
        sb.append("        e.setNome(\"Clinica Geral\");\n");
        sb.append("        e.setValorBase(150.0);\n");
        sb.append("        return e;\n");
        sb.append("    }\n\n");

        sb.append("    private static void cadastrarPaciente() {\n");
        sb.append("        System.out.print(\"Nome do paciente: \");\n");
        sb.append("        String nome = scanner.nextLine().trim();\n");
        sb.append("        System.out.print(\"CPF: \");\n");
        sb.append("        String cpf = scanner.nextLine().trim();\n\n");
        sb.append("        Prontuario prontuario = new Prontuario();\n");
        sb.append("        prontuario.setNumero(\"PRT-\" + String.format(\"%04d\", pacientes.size() + 1));\n");
        sb.append("        prontuario.setDataAbertura(\"2026-06-20\");\n\n");
        sb.append("        Paciente p = new Paciente();\n");
        sb.append("        p.setNome(nome);\n");
        sb.append("        p.setCpf(cpf);\n");
        sb.append("        p.setProntuario(prontuario);\n");
        sb.append("        pacientes.add(p);\n");
        sb.append("        System.out.println(\"Paciente cadastrado com sucesso! (id: \" + (pacientes.size() - 1) + \")\");\n");
        sb.append("    }\n\n");

        sb.append("    private static void cadastrarMedico() {\n");
        sb.append("        System.out.print(\"Nome do medico: \");\n");
        sb.append("        String nome = scanner.nextLine().trim();\n");
        sb.append("        System.out.print(\"CRM: \");\n");
        sb.append("        String crm = scanner.nextLine().trim();\n\n");
        sb.append("        Medico m = new Medico();\n");
        sb.append("        m.setNome(nome);\n");
        sb.append("        m.setCrm(crm);\n");
        sb.append("        m.setAtivo(true);\n");
        sb.append("        m.getEspecialidades().add(especialidadePadrao);\n");
        sb.append("        medicos.add(m);\n");
        sb.append("        System.out.println(\"Medico cadastrado com sucesso! (id: \" + (medicos.size() - 1) + \")\");\n");
        sb.append("    }\n\n");

        sb.append("    private static void agendarConsulta() {\n");
        sb.append("        if (pacientes.isEmpty() || medicos.isEmpty()) {\n");
        sb.append("            System.out.println(\"E necessario ter ao menos 1 paciente e 1 medico cadastrados.\");\n");
        sb.append("            return;\n");
        sb.append("        }\n");
        sb.append("        listarPacientes();\n");
        sb.append("        System.out.print(\"Escolha o id do paciente: \");\n");
        sb.append("        int idPaciente = lerInteiro();\n");
        sb.append("        if (idPaciente < 0 || idPaciente >= pacientes.size()) {\n");
        sb.append("            System.out.println(\"Id de paciente invalido.\");\n");
        sb.append("            return;\n");
        sb.append("        }\n");
        sb.append("        listarMedicos();\n");
        sb.append("        System.out.print(\"Escolha o id do medico: \");\n");
        sb.append("        int idMedico = lerInteiro();\n");
        sb.append("        if (idMedico < 0 || idMedico >= medicos.size()) {\n");
        sb.append("            System.out.println(\"Id de medico invalido.\");\n");
        sb.append("            return;\n");
        sb.append("        }\n");
        sb.append("        System.out.print(\"Data e hora (ex: 2026-06-20 14:00): \");\n");
        sb.append("        String dataHora = scanner.nextLine().trim();\n\n");
        sb.append("        Consulta c = new Consulta();\n");
        sb.append("        c.setDataHora(dataHora);\n");
        sb.append("        c.setDuracaoMinutos(30);\n");
        sb.append("        c.setPaciente(pacientes.get(idPaciente));\n");
        sb.append("        c.setMedico(medicos.get(idMedico));\n");
        sb.append("        c.setEspecialidade(especialidadePadrao);\n");
        sb.append("        consultas.add(c);\n");
        sb.append("        System.out.println(\"Consulta agendada com sucesso!\");\n");
        sb.append("    }\n\n");

        sb.append("    private static void listarPacientes() {\n");
        sb.append("        System.out.println(\"\\n-- Pacientes --\");\n");
        sb.append("        if (pacientes.isEmpty()) { System.out.println(\"(nenhum cadastrado)\"); return; }\n");
        sb.append("        for (int i = 0; i < pacientes.size(); i++) {\n");
        sb.append("            Paciente p = pacientes.get(i);\n");
        sb.append("            System.out.println(\"[\" + i + \"] \" + p.getNome() + \" - CPF: \" + p.getCpf());\n");
        sb.append("        }\n");
        sb.append("    }\n\n");

        sb.append("    private static void listarMedicos() {\n");
        sb.append("        System.out.println(\"\\n-- Medicos --\");\n");
        sb.append("        if (medicos.isEmpty()) { System.out.println(\"(nenhum cadastrado)\"); return; }\n");
        sb.append("        for (int i = 0; i < medicos.size(); i++) {\n");
        sb.append("            Medico m = medicos.get(i);\n");
        sb.append("            System.out.println(\"[\" + i + \"] \" + m.getNome() + \" - CRM: \" + m.getCrm());\n");
        sb.append("        }\n");
        sb.append("    }\n\n");

        sb.append("    private static void listarConsultas() {\n");
        sb.append("        System.out.println(\"\\n-- Consultas --\");\n");
        sb.append("        if (consultas.isEmpty()) { System.out.println(\"(nenhuma agendada)\"); return; }\n");
        sb.append("        for (int i = 0; i < consultas.size(); i++) {\n");
        sb.append("            Consulta c = consultas.get(i);\n");
        sb.append("            System.out.println(\"[\" + i + \"] \" + c.getDataHora() + \" - Paciente: \" + c.getPaciente().getNome() + \" - Medico: \" + c.getMedico().getNome());\n");
        sb.append("        }\n");
        sb.append("    }\n\n");

        sb.append("    private static int lerInteiro() {\n");
        sb.append("        try {\n");
        sb.append("            return Integer.parseInt(scanner.nextLine().trim());\n");
        sb.append("        } catch (NumberFormatException e) {\n");
        sb.append("            return -1;\n");
        sb.append("        }\n");
        sb.append("    }\n");

        sb.append("}\n");

        FileWriter writer = new FileWriter(new File(outputDir, "App.java"));
        writer.write(sb.toString());
        writer.close();
    }
}
