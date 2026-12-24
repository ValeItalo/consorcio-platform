import { CommonModule, CurrencyPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  AssembleiaDetalhe,
  AssembleiaResumo,
  Cota,
  Grupo,
  SituacaoCota,
  VerificacaoAssembleia,
} from '../../models/consorcio.models';
import { ConsorcioApiService } from '../../services/consorcio-api.service';

type AbaAtiva = 'apurar' | 'historico' | 'cotas';

@Component({
  selector: 'app-grupo-detalhe-page',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, CurrencyPipe, DatePipe],
  templateUrl: './grupo-detalhe-page.component.html',
  styleUrl: './grupo-detalhe-page.component.css',
})
export class GrupoDetalhePageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(ConsorcioApiService);

  readonly grupo = signal<Grupo | null>(null);
  readonly cotas = signal<Cota[]>([]);
  readonly assembleias = signal<AssembleiaResumo[]>([]);
  readonly abaAtiva = signal<AbaAtiva>('apurar');

  readonly carregando = signal(false);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);

  novoFundo = 0;
  readonly salvandoFundo = signal(false);

  cotaNumero = 1;
  consorciadoNome = '';
  consorciadoEmail = '';
  readonly salvandoCota = signal(false);

  assembleiaNumero = 1;
  dataAssembleia = new Date().toISOString().slice(0, 10);
  premio1 = '';
  premio2 = '';
  premio3 = '';
  premio4 = '';
  premio5 = '';
  readonly apurando = signal(false);
  readonly ultimaApuracao = signal<AssembleiaDetalhe | null>(null);

  readonly assembleiaSelecionada = signal<AssembleiaDetalhe | null>(null);
  readonly verificacao = signal<VerificacaoAssembleia | null>(null);
  readonly verificando = signal(false);

  private grupoId = '';

  ngOnInit(): void {
    this.grupoId = this.route.snapshot.paramMap.get('id') ?? '';
    this.gerarPremiosAleatorios();
    this.carregarTudo();
  }

  carregarTudo(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.api.buscarGrupo(this.grupoId).subscribe({
      next: (g) => {
        this.grupo.set(g);
        this.novoFundo = g.fundoDisponivel;
        this.carregando.set(false);
        this.carregarCotas();
        this.carregarAssembleias();
      },
      error: (err) => {
        this.erro.set(ConsorcioApiService.extrairMensagemErro(err));
        this.carregando.set(false);
      },
    });
  }

  carregarCotas(): void {
    this.api.listarCotas(this.grupoId).subscribe({
      next: (lista) => {
        this.cotas.set(lista);
        const maior = lista.reduce((max, c) => Math.max(max, c.numero), 0);
        this.cotaNumero = maior + 1;
      },
      error: (err) => this.erro.set(ConsorcioApiService.extrairMensagemErro(err)),
    });
  }

  carregarAssembleias(): void {
    this.api.listarAssembleias(this.grupoId).subscribe({
      next: (lista) => {
        this.assembleias.set(lista);
        const maior = lista.reduce((max, a) => Math.max(max, a.assembleia), 0);
        this.assembleiaNumero = maior + 1;
      },
      error: (err) => this.erro.set(ConsorcioApiService.extrairMensagemErro(err)),
    });
  }

  selecionarAba(aba: AbaAtiva): void {
    this.abaAtiva.set(aba);
    this.erro.set(null);
    this.sucesso.set(null);
  }

  atualizarFundo(): void {
    this.salvandoFundo.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    this.api.atualizarFundo(this.grupoId, Number(this.novoFundo)).subscribe({
      next: (atualizado) => {
        this.grupo.set(atualizado);
        this.novoFundo = atualizado.fundoDisponivel;
        this.sucesso.set('Saldo do fundo comum atualizado com sucesso.');
        this.salvandoFundo.set(false);
      },
      error: (err) => {
        this.erro.set(ConsorcioApiService.extrairMensagemErro(err));
        this.salvandoFundo.set(false);
      },
    });
  }

  cadastrarCota(): void {
    this.salvandoCota.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    const emailLimpo = this.consorciadoEmail.trim();
    this.api
      .criarCota(this.grupoId, {
        numero: Number(this.cotaNumero),
        consorciado: {
          nome: this.consorciadoNome.trim(),
          email: emailLimpo ? emailLimpo : null,
        },
      })
      .subscribe({
        next: (criada) => {
          this.sucesso.set(`Cota #${criada.numero} cadastrada com sucesso.`);
          this.consorciadoNome = '';
          this.consorciadoEmail = '';
          this.cotaNumero = criada.numero + 1;
          this.salvandoCota.set(false);
          this.carregarCotas();
        },
        error: (err) => {
          this.erro.set(ConsorcioApiService.extrairMensagemErro(err));
          this.salvandoCota.set(false);
        },
      });
  }

  alternarSituacao(cota: Cota): void {
    const novaSituacao: SituacaoCota =
      cota.situacao === 'ADIMPLENTE' ? 'INADIMPLENTE' : 'ADIMPLENTE';
    this.erro.set(null);
    this.sucesso.set(null);

    this.api.alterarSituacaoCota(this.grupoId, cota.numero, novaSituacao).subscribe({
      next: (atualizada) => {
        this.cotas.update((lista) =>
          lista.map((c) => (c.numero === atualizada.numero ? atualizada : c))
        );
        this.sucesso.set(
          `Situação da cota #${atualizada.numero} alterada para ${atualizada.situacao}.`
        );
      },
      error: (err) => this.erro.set(ConsorcioApiService.extrairMensagemErro(err)),
    });
  }

  gerarPremiosAleatorios(): void {
    const sortear5Digitos = () =>
      Math.floor(Math.random() * 100000)
        .toString()
        .padStart(5, '0');
    this.premio1 = sortear5Digitos();
    this.premio2 = sortear5Digitos();
    this.premio3 = sortear5Digitos();
    this.premio4 = sortear5Digitos();
    this.premio5 = sortear5Digitos();
  }

  preencherExemploFS1(): void {
    this.premio1 = '54213';
    this.premio2 = '87610';
    this.premio3 = '02950';
    this.premio4 = '11112';
    this.premio5 = '99999';
  }

  apurarSorteio(): void {
    this.apurando.set(true);
    this.erro.set(null);
    this.sucesso.set(null);

    const premios = [
      this.premio1.trim(),
      this.premio2.trim(),
      this.premio3.trim(),
      this.premio4.trim(),
      this.premio5.trim(),
    ];

    this.api
      .apurarAssembleia(this.grupoId, {
        numero: Number(this.assembleiaNumero),
        dataAssembleia: this.dataAssembleia,
        premiosLoteriaFederal: premios,
      })
      .subscribe({
        next: (resultado) => {
          this.ultimaApuracao.set(resultado);
          this.apurando.set(false);
          this.sucesso.set(
            resultado.resultado === 'CONTEMPLADA'
              ? `Assembleia #${resultado.assembleia} apurada: cota #${resultado.cotaContemplada} contemplada!`
              : `Assembleia #${resultado.assembleia} apurada sem contemplação (${resultado.motivo}).`
          );
          this.gerarPremiosAleatorios();
          this.carregarTudo();
        },
        error: (err) => {
          this.erro.set(ConsorcioApiService.extrairMensagemErro(err));
          this.apurando.set(false);
        },
      });
  }

  auditarAssembleiaRecente(numero: number): void {
    this.abaAtiva.set('historico');
    this.abrirAssembleia(numero, true);
  }

  abrirAssembleia(numero: number, verificarImediatamente = false): void {
    this.erro.set(null);
    this.verificacao.set(null);
    this.api.buscarAssembleia(this.grupoId, numero).subscribe({
      next: (detalhe) => {
        this.assembleiaSelecionada.set(detalhe);
        if (verificarImediatamente) {
          this.verificarReprodutibilidade(numero);
        }
      },
      error: (err) => this.erro.set(ConsorcioApiService.extrairMensagemErro(err)),
    });
  }

  verificarReprodutibilidade(numero: number): void {
    this.verificando.set(true);
    this.erro.set(null);
    this.api.verificarAssembleia(this.grupoId, numero).subscribe({
      next: (res) => {
        this.verificacao.set(res);
        this.verificando.set(false);
      },
      error: (err) => {
        this.erro.set(ConsorcioApiService.extrairMensagemErro(err));
        this.verificando.set(false);
      },
    });
  }

  classeCartaoCota(cota: Cota): string {
    if (cota.contemplada) return 'cota-chip contemplada';
    if (cota.situacao === 'INADIMPLENTE') return 'cota-chip inadimplente';
    return 'cota-chip apta';
  }

  rotuloEstrategia(estrategia: string): string {
    if (estrategia === 'ALTERNADA_CIRCULAR') return 'Alternada circular (dá a volta)';
    if (estrategia === 'ALTERNADA_CIMA_PRIMEIRO') return 'Alternada (cima primeiro)';
    return 'Superior depois inferior';
  }

  formatarPremio(numero: number): string {
    return String(numero).padStart(5, '0');
  }

  explicarCalculo(res: AssembleiaDetalhe, tamanho: number): string {
    const premioStr = String(res.numeroFormado).padStart(5, '0');
    const resto = res.numeroFormado % tamanho;
    const bilhetesPorCota = Math.floor(res.limiteFaixaJusta / tamanho);
    const chancePct = (100 / tamanho).toFixed(2).replace('.', ',');
    const descarte =
      res.premioUtilizado > 1
        ? `${res.premioUtilizado - 1} prêmio(s) anterior(es) caíram na faixa excluída (≥ ${res.limiteFaixaJusta}) e foram descartados. `
        : '';
    const conta =
      resto === 0
        ? `${premioStr} mod ${tamanho} = 0 → Cota #${tamanho}`
        : `${premioStr} mod ${tamanho} = ${resto} → Cota #${res.cotaSorteada}`;
    return `${descarte}${res.premioUtilizado}º prêmio (${premioStr}) aceito na faixa justa (00000 a ${res.limiteFaixaJusta - 1}): ${conta}. Cada cota possui exatamente ${bilhetesPorCota.toLocaleString('pt-BR')} bilhetes válidos (${chancePct}% de chance igual para todos).`;
  }
}
