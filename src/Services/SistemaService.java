package Services;

import Entities.PacienteEntity;
import Entities.ObitoEntity;
import Entities.TesteEntity;
import Repositories.PacienteRepository;
import Repositories.ObitoRepository;
import Repositories.TesteRepository;

import java.util.*;
import java.io.*;
import java.time.format.*;
import java.time.*;

public class SistemaService {

    private final PacienteRepository pacienteRepository;
    private final ObitoRepository obitoRepository;
    private final TesteRepository testeRepository;

    public SistemaService() {
        this.pacienteRepository = new PacienteRepository();
        this.obitoRepository = new ObitoRepository();
        this.testeRepository = new TesteRepository();
    }

    // ----------- PACIENTES -----------
    public void cadastrarPaciente(PacienteEntity paciente) {
        if (pacienteRepository.buscarPorCpf(paciente.getCpf()) != null) {
            System.err.println("Erro: CPF já cadastrado");
            return;
        }   
        pacienteRepository.inserir(paciente);
    }

    public void importarPacientesDeTxt(String caminhoArquivo) {
        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(",");
                if (campos.length >= 5) {
                    PacienteEntity paciente = new PacienteEntity(
                        campos[0].trim(),
                        campos[1].trim(), 
                        campos[2].trim(), 
                        campos[3].trim(), 
                        campos[4].trim()  
                    );
                    cadastrarPaciente(paciente);
                }
            }
            System.out.println("Importação de TXT concluída.");
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void importarTudoDeBinario(String caminhoArquivo) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(caminhoArquivo))) {
            List<PacienteEntity> pacientes = (List<PacienteEntity>) ois.readObject();
            List<TesteEntity> testes = (List<TesteEntity>) ois.readObject();
            List<ObitoEntity> obitos = (List<ObitoEntity>) ois.readObject();

            // Inserir ou atualizar pacientes
            for (PacienteEntity p : pacientes) {
                if (pacienteRepository.buscarPorCpf(p.getCpf()) == null) {
                    pacienteRepository.inserir(p);
                } else {
                    pacienteRepository.atualizar(p);
                }
            }

            // Inserir ou atualizar testes
            for (TesteEntity t : testes) {
                if (testeRepository.buscarPorCpfPaciente(t.getCpfPaciente()) == null) {
                    testeRepository.inserir(t);
                } else {
                    testeRepository.atualizar(t);
                }
            }

            // Inserir ou atualizar óbitos
            for (ObitoEntity o : obitos) {
                if (obitoRepository.buscarPorCpfPaciente(o.getCpfPaciente()) == null) {
                    obitoRepository.inserir(o);
                } else {
                    obitoRepository.atualizar(o);
                }
            }

            System.out.println("Importação completa.");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro na importação: " + e.getMessage());
        }
    }

    public List<PacienteEntity> listarPacientes() {
        return pacienteRepository.listarTodos();
    }

    public List<PacienteEntity> listarPacientesAlpha() {
        List<PacienteEntity> pacientes = new ArrayList<>(pacienteRepository.listarTodos());
        pacientes.sort(Comparator.comparing(PacienteEntity::getNome, String.CASE_INSENSITIVE_ORDER));
        return pacientes;
    }

    public List<String> listarNomes() {
        return pacienteRepository.listarNomes();
    }

    public PacienteEntity buscarPaciente(String cpf) {
        return pacienteRepository.buscarPorCpf(cpf);
    }

    public List<PacienteEntity> buscarPacientesPorTermo(String termo) {
        return pacienteRepository.buscarPorTermo(termo);
    }

    public void deletarPaciente(String cpf) {
        if (pacienteRepository.buscarPorCpf(cpf) == null) {
            System.err.println("Erro: Pessoa não encontrada.");
            return;
        }
        pacienteRepository.deletarPorCpf(cpf);
    }

    public void atualizarPaciente(PacienteEntity pacienteAtualizado) {
        if (pacienteRepository.buscarPorCpf(pacienteAtualizado.getCpf()) == null) {
            System.err.println("Erro: Pessoa não encontrada.");
            return;
        }
        pacienteRepository.atualizar(pacienteAtualizado);
    }

    public void exportarBinario(String caminhoArquivo) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(caminhoArquivo))) {
            List<PacienteEntity> pacientes = pacienteRepository.listarTodos();
            List<TesteEntity> testes = testeRepository.listarTodos();
            List<ObitoEntity> obitos = obitoRepository.listarTodos(); 

            oos.writeObject(pacientes);
            oos.writeObject(testes);
            oos.writeObject(obitos);

            System.out.println("Exportação completa realizada.");
        } catch (IOException e) {
            System.err.println("Erro na exportação: " + e.getMessage());
        }
    }

    public void exportarPacientesParaTxt(String caminho) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(caminho))) {
            for (PacienteEntity p : pacienteRepository.listarTodos()) {
                pw.println(p.getNome() + "," + p.getCpf() + "," + p.getDataNasc() + "," + p.getCidade() + "," + p.getEstado());
            }
        } catch (IOException e) {
            System.err.println("Erro ao exportar pacientes TXT: " + e.getMessage());
        }
    }

    public void exportarCsvEstatisticasMensais(String caminhoArquivo) {
        Map<String, Integer> totalPorMes = new HashMap<>();
        Map<String, Integer> testadosPorMes = new HashMap<>();
        Map<String, Integer> positivosPorMes = new HashMap<>();
        Map<String, Integer> obitosPorMes = new HashMap<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");

        LocalDate primeiroMes = null;
        LocalDate ultimoMes = LocalDate.now().withDayOfMonth(1); // <-- até o mês atual

        for (PacienteEntity p : pacienteRepository.listarTodos()) {
            try {
                LocalDate nascimento = LocalDate.parse(p.getDataNasc(), formatter);
                String chave = nascimento.getYear() + "-" + String.format("%02d", nascimento.getMonthValue());
                totalPorMes.merge(chave, 1, Integer::sum);
            } catch (Exception e) {
                System.err.println("Data de nascimento inválida para paciente: " + p.getCpf());
            }
        }

        for (TesteEntity t : testeRepository.listarTodos()) {
            try {
                LocalDate dataTeste = LocalDate.parse(t.getData(), formatter);
                String chave = dataTeste.getYear() + "-" + String.format("%02d", dataTeste.getMonthValue());

                testadosPorMes.merge(chave, 1, Integer::sum);

                if ("Positivo".equalsIgnoreCase(t.getResultado())) {
                    positivosPorMes.merge(chave, 1, Integer::sum);
                }

                if (primeiroMes == null || dataTeste.isBefore(primeiroMes)) {
                    primeiroMes = dataTeste.withDayOfMonth(1);
                }

            } catch (Exception e) {
                System.err.println("Data de teste inválida.");
            }
        }

        for (ObitoEntity o : obitoRepository.listarTodos()) {
            try {
                LocalDate dataObito = LocalDate.parse(o.getData(), formatter);
                String chave = dataObito.getYear() + "-" + String.format("%02d", dataObito.getMonthValue());
                obitosPorMes.merge(chave, 1, Integer::sum);

                if (primeiroMes == null || dataObito.isBefore(primeiroMes)) {
                    primeiroMes = dataObito.withDayOfMonth(1);
                }

            } catch (Exception e) {
                System.err.println("Data de óbito inválida.");
            }
        }

        if (primeiroMes == null) {
            System.err.println("Não foi possível determinar o mês inicial (sem dados de teste/óbito).");
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(caminhoArquivo))) {
            writer.println("Mes/Ano,Total de Pacientes,Pacientes Testados,Pacientes Doentes,Obito");

            LocalDate mesAtual = primeiroMes;
            while (!mesAtual.isAfter(ultimoMes)) {
                String chave = mesAtual.getYear() + "-" + String.format("%02d", mesAtual.getMonthValue());
                String mesAno = String.format("%02d/%d", mesAtual.getMonthValue(), mesAtual.getYear());

                int total = totalPorMes.getOrDefault(chave, 0);
                int testados = testadosPorMes.getOrDefault(chave, 0);
                int positivos = positivosPorMes.getOrDefault(chave, 0);
                int obitos = obitosPorMes.getOrDefault(chave, 0);

                writer.printf("%s,%d,%d,%d,%d%n", mesAno, total, testados, positivos, obitos);

                mesAtual = mesAtual.plusMonths(1);
            }

            System.out.println("Exportação CSV estatística mensal concluída.");
        } catch (IOException e) {
            System.err.println("Erro ao exportar CSV: " + e.getMessage());
        }
    }

    public Map<String, Integer> obterEstatisticas() {
        int naoTestados = 0;
        int positivos = 0;
        int negativos = 0;
        int obitos = obitoRepository.listarTodos().size();

        List<PacienteEntity> pacientes = pacienteRepository.listarTodos();

        for (PacienteEntity p : pacientes) {
            var teste = testeRepository.buscarPorCpfPaciente(p.getCpf());
            var obito = obitoRepository.buscarPorCpfPaciente(p.getCpf());

            if (obito != null) continue; // já contabilizado

            if (teste == null) {
                naoTestados++;
            } else {
                if ("Positivo".equalsIgnoreCase(teste.getResultado())) {
                    positivos++;
                } else if ("Negativo".equalsIgnoreCase(teste.getResultado())) {
                    negativos++;
                }
            }
        }

        Map<String, Integer> estatisticas = new HashMap<>();
        estatisticas.put("Não Testados", naoTestados);
        estatisticas.put("Negativos", negativos);
        estatisticas.put("Positivos", positivos);
        estatisticas.put("Óbitos", obitos);

        return estatisticas;
    }

    public String formatarData(String data) {
        if (data.length() != 8) return data;
        return data.substring(0, 2) + "/" + data.substring(2, 4) + "/" + data.substring(4, 8);
    }
    
    public String formatarCpf(String cpf) {
        if (cpf.length() != 11) return cpf;
        return cpf.substring(0, 3) + "." +
            cpf.substring(3, 6) + "." +
            cpf.substring(6, 9) + "-" +
            cpf.substring(9, 11);
    }

    // ----------- TESTES -----------
    public void registrarTeste(TesteEntity teste) {
        if (pacienteRepository.buscarPorCpf(teste.getCpfPaciente()) == null)
            throw new IllegalArgumentException("Paciente não encontrado.");

        TesteEntity existente = testeRepository.buscarPorCpfPaciente(teste.getCpfPaciente());
        if (existente != null) {
            testeRepository.atualizar(teste);
        } else {
            testeRepository.inserir(teste);
        }   
    }

    public void importarTestesDeTxt(String caminhoArquivo) {
        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(",");
                if (campos.length >= 3) {
                    String cpf = campos[0].trim();
                    String data = campos[1].trim();
                    String resultado = campos[2].trim();

                    // Verifica se paciente existe
                    if (buscarPaciente(cpf) != null) {
                        TesteEntity teste = new TesteEntity(cpf, data, resultado);
                        registrarTeste(teste);
                    } else {
                        System.err.println("CPF não encontrado: " + cpf);
                    }
                }
            }
            System.out.println("Importação de testes concluída.");
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de testes: " + e.getMessage());
        }
    }

    public void exportarTestesParaTxt(String caminho) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(caminho))) {
            for (TesteEntity t : testeRepository.listarTodos()) {
                pw.println(t.getCpfPaciente() + "," + t.getData() + "," + t.getResultado());
            }
        } catch (IOException e) {
            System.err.println("Erro ao exportar testes TXT: " + e.getMessage());
        }
    }

    public void deletarTeste(String cpf) {
        if (pacienteRepository.buscarPorCpf(cpf) == null) {
            System.err.println("Erro: Pessoa não encontrada.");
            return;
        }
        testeRepository.deletarPorCpf(cpf);
    }

    public TesteEntity buscarTeste(String cpf) {
        if (pacienteRepository.buscarPorCpf(cpf) == null) {
            System.err.println("Erro: Pessoa não encontrada.");
            return null;
        }
        return testeRepository.buscarPorCpfPaciente(cpf);
    }

    // ----------- ÓBITOS -----------
    public void registrarObito(ObitoEntity obito) {
        if (pacienteRepository.buscarPorCpf(obito.getCpfPaciente()) == null) {
            System.err.println("Erro: Paciente não encontrado.");
            return;
        }
        obitoRepository.inserir(obito);
    }


    public void importarObitosDeTxt(String caminhoArquivo) {
        try (BufferedReader br = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            while ((linha = br.readLine()) != null) {
                String[] campos = linha.split(",");
                if (campos.length >= 2) {
                    String cpf = campos[0].trim();
                    String data = campos[1].trim();

                    if (buscarPaciente(cpf) != null) {
                        ObitoEntity obito = new ObitoEntity(cpf, data);
                        registrarObito(obito);
                    } else {
                        System.err.println("CPF não encontrado (óbito): " + cpf);
                    }
                }
            }
            System.out.println("Importação de óbitos concluída.");
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de óbitos: " + e.getMessage());
        }
    }

    public void exportarObitosParaTxt(String caminho) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(caminho))) {
            for (ObitoEntity o : obitoRepository.listarTodos()) {
                pw.println(o.getCpfPaciente() + "," + o.getData());
            }
        } catch (IOException e) {
            System.err.println("Erro ao exportar óbitos TXT: " + e.getMessage());
        }
    }

    public void atualizarObito(ObitoEntity obito) {
        if (pacienteRepository.buscarPorCpf(obito.getCpfPaciente()) == null) {
            System.err.println("Erro: Pessoa não encontrada.");
            return;
        }
        obitoRepository.atualizar(obito);
    }

    public void deletarObito(String cpf) {
        if (pacienteRepository.buscarPorCpf(cpf) == null) {
            System.err.println("Erro: Pessoa não encontrada.");
            return;
        }
        obitoRepository.deletarPorCpf(cpf);
    }

    public ObitoEntity buscarObito(String cpf) {
        if (pacienteRepository.buscarPorCpf(cpf) == null) {
            System.err.println("Erro: Pessoa não encontrada.");
            return null;
        }
        return obitoRepository.buscarPorCpfPaciente(cpf);
    }
}