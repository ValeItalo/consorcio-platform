import { CommonModule, CurrencyPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { concatMap, from, lastValueFrom, toArray } from 'rxjs';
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
  fundoDisponivel = 0;
  preencherCotasAutomaticamente = false;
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
    this.mostrarFormulario.update((v) => !v);
    this.erro.set(null);
    this.sucesso.set(null);
    this.mostrarInfoEstrategia.set(false);
  }

  preencherComExemplo(): void {
    const qtd = Math.max(2, Math.min(9999, Number(this.tamanho) || 15));
    this.tamanho = qtd;
    this.nome = `Grupo Exemplo — ${qtd} Cotas`;
    this.valorCredito = 5000;
    this.fundoDisponivel = 15000;
    this.preencherCotasAutomaticamente = true;
    this.erro.set(null);
    this.sucesso.set(
      `Campos preenchidos para ${qtd} cotas. Clique em "Criar grupo" para gerar o grupo e cadastrar as ${qtd} cotas automaticamente.`
    );
  }

  async criarGrupo(): Promise<void> {
    const qtdCotas = Number(this.tamanho);
    const payload: CriarGrupoRequest = {
      nome: this.nome.trim(),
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
        this.progressoCotas.set(`Cadastrando ${limiteAuto} cotas de exemplo...`);
        const numeros = Array.from({ length: limiteAuto }, (_, i) => i + 1);

        await lastValueFrom(
          from(numeros).pipe(
            concatMap((numero) =>
              this.api.criarCota(criado.id, {
                numero,
                consorciado: this.gerarConsorciadoExemplo(numero),
              })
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
      this.preencherCotasAutomaticamente = false;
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
