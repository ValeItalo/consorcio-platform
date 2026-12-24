import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { concatMap, from, lastValueFrom, of, switchMap, toArray } from 'rxjs';
import {
  CriarGrupoRequest,
  Grupo,
  TipoEstrategiaAproximacao,
} from '../../models/consorcio.models';
import { ConsorcioApiService } from '../../services/consorcio-api.service';

const NOMES_BASE = [
  'Ana Paula',
  'Bruno Henrique',
  'Carla Mendes',
  'Diego Almeida',
  'Eduarda Ferreira',
  'Felipe Oliveira',
  'Gabriela Souza',
  'Henrique Barbosa',
  'Isabela Ribeiro',
  'João Pedro',
  'Larissa Martins',
  'Lucas Nogueira',
  'Mariana Castro',
  'Matheus Duarte',
  'Natália Freitas',
  'Otávio Cunha',
  'Patrícia Ramos',
  'Rafael Teixeira',
  'Sofia Monteiro',
  'Thiago Azevedo',
];

const SOBRENOMES_BASE = [
  'Costa',
  'Lima',
  'Rocha',
  'Silva',
  'Nunes',
  'Santos',
  'Martins',
  'Dias',
  'Gomes',
  'Carvalho',
];

@Component({
  selector: 'app-grupos-page',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, CurrencyPipe],
  templateUrl: './grupos-page.component.html',
  styleUrl: './grupos-page.component.css',
})
export class GruposPageComponent implements OnInit {
  private readonly api = inject(ConsorcioApiService);
  private readonly router = inject(Router);

  readonly grupos = signal<Grupo[]>([]);
  readonly carregando = signal(false);
  readonly salvando = signal(false);
  readonly progressoCotas = signal<string | null>(null);
  readonly erro = signal<string | null>(null);
  readonly sucesso = signal<string | null>(null);
  readonly mostrarFormulario = signal(false);
  readonly mostrarInfoEstrategia = signal(false);

  readonly totalFundo = computed(() =>
    this.grupos().reduce((acc, g) => acc + g.fundoDisponivel, 0)
  );
  readonly totalCapacidadeCotas = computed(() =>
    this.grupos().reduce((acc, g) => acc + g.tamanho, 0)
  );

  nome = '';
  tamanho = 15;
  valorCredito = 5000;
  fundoDisponivel = 15000;
  preencherCotasAutomaticamente = true;
  readonly estrategiaFixa: TipoEstrategiaAproximacao = 'ALTERNADA_CIRCULAR';

  ngOnInit(): void {
    this.carregarGrupos();
  }

  carregarGrupos(): void {
    this.carregando.set(true);
    this.erro.set(null);
    this.api.listarGrupos().subscribe({
      next: (lista) => {
        this.grupos.set(lista);
        this.carregando.set(false);
      },
      error: (err) => {
        this.erro.set(ConsorcioApiService.extrairMensagemErro(err));
        this.carregando.set(false);
      },
    });
  }

  alternarFormulario(): void {
    const vaiAbrir = !this.mostrarFormulario();
    this.mostrarFormulario.set(vaiAbrir);
    this.erro.set(null);
    this.sucesso.set(null);
    this.mostrarInfoEstrategia.set(false);
    if (vaiAbrir) {
      this.aplicarPadraoNovoGrupo();
    }
  }

  aoMudarTamanho(): void {
    const qtd = Math.max(2, Math.min(9999, Number(this.tamanho) || 15));
    this.fundoDisponivel = this.calcularFundoSugerido(qtd, Number(this.valorCredito) || 5000);
  }

  preencherComExemplo(): void {
    const qtd = Math.max(2, Math.min(9999, Number(this.tamanho) || 15));
    this.tamanho = qtd;
    this.nome = this.gerarProximoNomeGrupo();
    this.valorCredito = 5000;
    this.fundoDisponivel = this.calcularFundoSugerido(qtd, this.valorCredito);
    this.preencherCotasAutomaticamente = true;
    this.erro.set(null);
    const qtdInadimplentes = this.escolherNumerosInadimplentes(Math.min(qtd, 100)).size;
    this.sucesso.set(
      `"${this.nome}" pronto com ${qtd} cotas (${qtdInadimplentes} inadimplentes) e fundo de R$ ${this.fundoDisponivel.toLocaleString('pt-BR', { minimumFractionDigits: 2 })}. Clique em "Criar grupo".`
    );
  }

  private aplicarPadraoNovoGrupo(): void {
    this.tamanho = 15;
    this.valorCredito = 5000;
    this.nome = this.gerarProximoNomeGrupo();
    this.fundoDisponivel = this.calcularFundoSugerido(this.tamanho, this.valorCredito);
    this.preencherCotasAutomaticamente = true;
  }

  private gerarProximoNomeGrupo(): string {
    const proximo = this.grupos().length + 1;
    return `Grupo ${String(proximo).padStart(2, '0')}`;
  }

  private calcularFundoSugerido(qtdCotas: number, credito: number): number {
    const contemplacoes = Math.max(2, Math.min(5, Math.floor(qtdCotas / 5)));
    return contemplacoes * credito;
  }

  private escolherNumerosInadimplentes(totalCotas: number): Set<number> {
    if (totalCotas < 4) return new Set();
    const alvo = Math.min(3, Math.floor(totalCotas / 3));
    const passo = Math.max(2, Math.floor(totalCotas / (alvo + 1)));
    const numeros = new Set<number>();
    for (let i = 1; i <= alvo; i++) {
      const n = Math.min(totalCotas - 1, i * passo + 1);
      numeros.add(n);
    }
    return numeros;
  }

  async criarGrupo(): Promise<void> {
    const qtdCotas = Number(this.tamanho);
    const payload: CriarGrupoRequest = {
      nome: this.nome.trim() || this.gerarProximoNomeGrupo(),
      tamanho: qtdCotas,
      valorCredito: Number(this.valorCredito),
      fundoDisponivel: Number(this.fundoDisponivel),
      modalidadesPermitidas: ['SORTEIO'],
      estrategiaAproximacao: this.estrategiaFixa,
    };

    this.salvando.set(true);
    this.progressoCotas.set(null);
    this.erro.set(null);
    this.sucesso.set(null);

    try {
      const criado = await lastValueFrom(this.api.criarGrupo(payload));
      this.grupos.update((lista) => [...lista, criado]);

      if (this.preencherCotasAutomaticamente) {
        const limiteAuto = Math.min(qtdCotas, 100);
        const inadimplentes = this.escolherNumerosInadimplentes(limiteAuto);
        this.progressoCotas.set(`Cadastrando ${limiteAuto} cotas de exemplo...`);
        const numeros = Array.from({ length: limiteAuto }, (_, i) => i + 1);

        await lastValueFrom(
          from(numeros).pipe(
            concatMap((numero) =>
              this.api
                .criarCota(criado.id, {
                  numero,
                  consorciado: this.gerarConsorciadoExemplo(numero),
                })
                .pipe(
                  switchMap((cotaCriada) =>
                    inadimplentes.has(numero)
                      ? this.api.alterarSituacaoCota(criado.id, numero, 'INADIMPLENTE')
                      : of(cotaCriada)
                  )
                )
            ),
            toArray()
          )
        );
      }

      const msgAuto = this.preencherCotasAutomaticamente
        ? ` com ${Math.min(qtdCotas, 100)} cotas de exemplo cadastradas`
        : '';
      this.sucesso.set(`Grupo "${criado.nome}" criado${msgAuto}.`);
      this.nome = '';
      this.progressoCotas.set(null);
      this.mostrarFormulario.set(false);
      this.salvando.set(false);

      if (msgAuto) {
        await this.router.navigate(['/grupos', criado.id]);
      }
    } catch (err) {
      this.erro.set(ConsorcioApiService.extrairMensagemErro(err));
      this.progressoCotas.set(null);
      this.salvando.set(false);
    }
  }

  rotuloEstrategia(): string {
    return 'Superior e depois inferior';
  }

  private gerarConsorciadoExemplo(numero: number): { nome: string; email: string } {
    const primeiro = NOMES_BASE[(numero - 1) % NOMES_BASE.length];
    const sobrenome =
      SOBRENOMES_BASE[Math.floor((numero - 1) / NOMES_BASE.length + numero) % SOBRENOMES_BASE.length];
    const nomeCompleto = `${primeiro} ${sobrenome}`;
    const slug = nomeCompleto
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .replace(/\s+/g, '.');
    return {
      nome: nomeCompleto,
      email: `${slug}.${numero}@exemplo.com`,
    };
  }
}
