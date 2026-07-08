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
@Profile("dev")
public class DevCatalogDataSeeder implements ApplicationRunner {

    private final InsumoRepository insumoRepository;
    private final PecaRepository pecaRepository;
    private final ServicoRepository servicoRepository;

    public DevCatalogDataSeeder(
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

        servicoRepository.save(new Servico(ObjectId.get().toHexString(), "Troca de óleo", "Troca de óleo do motor com filtro", new BigDecimal("180.00")));
        servicoRepository.save(new Servico(ObjectId.get().toHexString(), "Alinhamento e balanceamento", "Serviço de alinhamento e balanceamento", new BigDecimal("120.00")));
        servicoRepository.save(new Servico(ObjectId.get().toHexString(), "Diagnóstico eletrônico", "Leitura e interpretação de falhas eletrônicas", new BigDecimal("95.00")));
        servicoRepository.save(new Servico(ObjectId.get().toHexString(), "Revisão preventiva", "Verificação geral dos principais componentes", new BigDecimal("250.00")));
    }

    private void seedPecas() {
        if (!pecaRepository.listarTodos().isEmpty()) {
            return;
        }

        Peca peca1 = new Peca("Filtro de óleo", "FO-1001", new BigDecimal("35.90"), 50);
        peca1.setId(ObjectId.get().toHexString());
        pecaRepository.salvar(peca1);

        Peca peca2 = new Peca("Pastilha de freio", "PB-2040", new BigDecimal("149.90"), 25);
        peca2.setId(ObjectId.get().toHexString());
        pecaRepository.salvar(peca2);

        Peca peca3 = new Peca("Velas de ignição", "VI-3300", new BigDecimal("89.50"), 40);
        peca3.setId(ObjectId.get().toHexString());
        pecaRepository.salvar(peca3);

        Peca peca4 = new Peca("Bateria 60Ah", "BT-6000", new BigDecimal("699.00"), 12);
        peca4.setId(ObjectId.get().toHexString());
        pecaRepository.salvar(peca4);
    }

    private void seedInsumos() {
        if (!insumoRepository.listarTodos().isEmpty()) {
            return;
        }

        Insumo insumo1 = new Insumo("Óleo 5W30", "L", new BigDecimal("32.00"), new BigDecimal("120"));
        insumo1.setId(ObjectId.get().toHexString());
        insumoRepository.salvar(insumo1);

        Insumo insumo2 = new Insumo("Desengraxante", "L", new BigDecimal("18.50"), new BigDecimal("80"));
        insumo2.setId(ObjectId.get().toHexString());
        insumoRepository.salvar(insumo2);

        Insumo insumo3 = new Insumo("Graxa multiuso", "KG", new BigDecimal("24.90"), new BigDecimal("45"));
        insumo3.setId(ObjectId.get().toHexString());
        insumoRepository.salvar(insumo3);

        Insumo insumo4 = new Insumo("Fluido de freio", "L", new BigDecimal("41.00"), new BigDecimal("60"));
        insumo4.setId(ObjectId.get().toHexString());
        insumoRepository.salvar(insumo4);
    }
}
