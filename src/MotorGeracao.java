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
            
            System.out.println("Transformação M2T concluída! Java, SQL e Config gerados na pasta: " + outputDir.getPath());

        } catch (Exception e) {
            e.printStackTrace();
        }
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
                String type = mapearTipoJava(((EAttribute) feature).getEType().getName());
                sb.append("    private ").append(type).append(" ").append(feature.getName()).append(";\n");
            } else if (feature instanceof EReference) {
                EReference ref = (EReference) feature;
                String type = ref.getEReferenceType().getName();
                if (ref.isMany()) {
                    sb.append("    private List<").append(type).append("> ").append(feature.getName()).append(";\n");
                } else {
                    sb.append("    private ").append(type).append(" ").append(feature.getName()).append(";\n");
                }
            }
        }

        sb.append("\n    // Getters e Setters omitidos...\n");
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
}