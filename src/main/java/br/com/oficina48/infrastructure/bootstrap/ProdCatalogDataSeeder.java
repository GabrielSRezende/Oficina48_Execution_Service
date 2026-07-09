package br.com.oficina48.infrastructure.bootstrap;

import br.com.oficina48.domain.model.Insumo;
import br.com.oficina48.domain.model.Peca;
import br.com.oficina48.domain.model.Servico;
import br.com.oficina48.domain.repository.InsumoRepository;
import br.com.oficina48.domain.repository.PecaRepository;
import br.com.oficina48.domain.repository.ServicoRepository;
import org.bson.types.ObjectId;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@Profile("prod")
public class ProdCatalogDataSeeder implements ApplicationRunner {

    private final InsumoRepository insumoRepository;
    private final PecaRepository pecaRepository;
    private final ServicoRepository servicoRepository;

    public ProdCatalogDataSeeder(
            InsumoRepository insumoRepository,
            PecaRepository pecaRepository,
            ServicoRepository servicoRepository
    ) {
        this.insumoRepository = insumoRepository;
        this.pecaRepository = pecaRepository;
        this.servicoRepository = servicoRepository;
    }

    @Override
    public void run(org.springframework.boot.ApplicationArguments args) {
        seedServicos();
        seedPecas();
        seedInsumos();
    }

    private void seedServicos() {
        if (!servicoRepository.findAll().isEmpty()) {
            return;
        }

        servicoRepository.save(new Servico(
                "6a49547fd8b389374196c71c",
                "Troca de óleo",
                "Troca de óleo do motor com filtro",
                new BigDecimal("180.00")));

        servicoRepository.save(new Servico(
                "6a49547fd8b389374196c71d",
                "Alinhamento e balanceamento",
                "Serviço de alinhamento e balanceamento",
                new BigDecimal("120.00")));
    }

    private void seedPecas() {
        if (!pecaRepository.listarTodos().isEmpty()) {
            return;
        }

        Peca filtro = new Peca("Filtro de óleo", "FO-1001", new BigDecimal("35.90"), 50);
        filtro.setId("6a49547fd8b389374196c720");
        pecaRepository.salvar(filtro);

        Peca pastilha = new Peca("Pastilha de freio", "PB-2040", new BigDecimal("149.90"), 25);
        pastilha.setId("6a49547fd8b389374196c721");
        pecaRepository.salvar(pastilha);
    }

    private void seedInsumos() {
        if (!insumoRepository.listarTodos().isEmpty()) {
            return;
        }

        Insumo oleo = new Insumo("Óleo 5W30", "L", new BigDecimal("32.00"), new BigDecimal("120"));
        oleo.setId("6a49547fd8b389374196c724");
        insumoRepository.salvar(oleo);

        Insumo desengraxante = new Insumo("Desengraxante", "L", new BigDecimal("18.50"), new BigDecimal("80"));
        desengraxante.setId("6a49547fd8b389374196c725");
        insumoRepository.salvar(desengraxante);
    }
}